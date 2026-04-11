package com.example.hotelbooking.service;

import java.time.Duration;
import java.time.LocalDate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.example.hotelbooking.ai.AiChatContext;
import com.example.hotelbooking.ai.AiClientException;
import com.example.hotelbooking.ai.client.GroqAiClient;
import com.example.hotelbooking.ai.client.GroqAiClient.GroqOptions;
import com.example.hotelbooking.ai.client.GroqAiClient.Message;
import com.example.hotelbooking.config.AiProperties;
import com.example.hotelbooking.dto.chat.ChatRequest;
import com.example.hotelbooking.dto.chat.ChatResponse;
import com.example.hotelbooking.entity.Booking;
import com.example.hotelbooking.entity.ChatMessage;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.exception.BookingNotFoundException;
import com.example.hotelbooking.exception.ForbiddenException;
import com.example.hotelbooking.repository.BookingRepository;
import com.example.hotelbooking.repository.ChatMessageRepository;
import com.example.hotelbooking.repository.UserRepository;

@Service
public class ChatService {

    private static final Logger log = LoggerFactory.getLogger(ChatService.class);

    private static final String POLICIES_TEXT = "Standard check-in is 2:00 PM and check-out is 11:00 AM. "
            + "Cancellation is allowed only according to booking status and cutoff policy. "
            + "Booking modifications depend on availability and policy rules.";
    private static final int MAX_MESSAGE_LENGTH = 2000;
    private static final String AI_DOWN_FALLBACK_REPLY = "I'm in offline assistant mode right now, so I can still help "
            + "with booking status, hotel search guidance, and hotel policies.";

    private final GroqAiClient groqAiClient;
    private final AiProperties aiProperties;
    private final BookingRepository bookingRepository;
    private final BookingService bookingService;
    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;

    public ChatService(
            GroqAiClient groqAiClient,
            AiProperties aiProperties,
            BookingRepository bookingRepository,
            BookingService bookingService,
            ChatMessageRepository chatMessageRepository,
            UserRepository userRepository) {
        this.groqAiClient = groqAiClient;
        this.aiProperties = aiProperties;
        this.bookingRepository = bookingRepository;
        this.bookingService = bookingService;
        this.chatMessageRepository = chatMessageRepository;
        this.userRepository = userRepository;
    }

    public ChatResponse handleChat(ChatRequest request, Long currentUserIdOrNull) {
        validateRequest(request);

        Booking booking = resolveBookingContext(request.getBookingId(), currentUserIdOrNull);
        AiChatContext context = buildContext(currentUserIdOrNull, booking);

        String actionResult = trySimpleActions(request.getMessage(), request.getBookingId(), currentUserIdOrNull);
        String reply;
        try {
            String systemPrompt = buildSystemPrompt(context);
            double temperature = aiProperties.getTemperatureChat() != null
                    ? aiProperties.getTemperatureChat()
                    : 0.7d;
            int maxTokens = aiProperties.getMaxTokensChat() != null
                    ? aiProperties.getMaxTokensChat()
                    : 500;

            var messages = java.util.List.of(
                    new Message("system", systemPrompt),
                    new Message("user", request.getMessage()));

            GroqOptions options = new GroqOptions(
                    null,
                    temperature,
                    maxTokens,
                    Duration.ofSeconds(15));

            reply = groqAiClient.complete(messages, options);
            if (actionResult != null && !actionResult.isBlank()) {
                reply = actionResult + " " + reply;
            }
        } catch (AiClientException ex) {
            log.warn("AI chat generation failed; returning local offline reply", ex);
            reply = buildOfflineReply(request, booking, actionResult);
        }

        saveChatMessage(request.getMessage(), reply, currentUserIdOrNull, booking);
        log.info("Chat processed. bookingId={}, userId={}", request.getBookingId(), currentUserIdOrNull);

        return new ChatResponse(reply);
    }

    private void validateRequest(ChatRequest request) {
        if (request == null || request.getMessage() == null || request.getMessage().isBlank()) {
            throw new IllegalArgumentException("message must not be blank");
        }
        if (request.getMessage().length() > MAX_MESSAGE_LENGTH) {
            throw new IllegalArgumentException("message is too long; max allowed is " + MAX_MESSAGE_LENGTH + " characters");
        }
    }

    private Booking resolveBookingContext(Long bookingId, Long currentUserIdOrNull) {
        if (bookingId == null) {
            return null;
        }
        if (currentUserIdOrNull == null) {
            throw new ForbiddenException("Authentication is required when bookingId is provided");
        }

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found"));
        if (!booking.getUser().getId().equals(currentUserIdOrNull)) {
            throw new ForbiddenException("You are not authorized to access this booking");
        }
        return booking;
    }

    private AiChatContext buildContext(Long currentUserIdOrNull, Booking booking) {
        AiChatContext context = new AiChatContext();
        context.setRole(currentUserIdOrNull != null ? "USER" : "ANONYMOUS");
        context.setPoliciesText(POLICIES_TEXT);

        if (currentUserIdOrNull != null) {
            User user = userRepository.findById(currentUserIdOrNull).orElse(null);
            if (user != null) {
                context.setUserName(user.getName());
            }
        }

        if (booking != null) {
            context.setBookingSummary(
                    "You have a booking at " + booking.getHotel().getName()
                            + " in " + booking.getHotel().getCity()
                            + " from " + booking.getCheckInDate()
                            + " to " + booking.getCheckOutDate()
                            + ", status " + booking.getStatus() + ".");
        }

        return context;
    }

    private String buildSystemPrompt(AiChatContext context) {
        StringBuilder prompt = new StringBuilder();

        prompt.append("""
You are a friendly, polite, and clear support assistant for a Hotel Booking System.
You can answer any user question (general or hotel related), but when hotel
policies or bookings are provided you MUST follow them strictly.

Guidelines:
- Be concise but complete.
- Ask for missing information politely.
- When the user asks about booking status or cancellation and no booking is provided,
  ask them to share a booking id.
""");

        if (context != null) {
            if (context.getUserName() != null) {
                prompt.append("\nUser name: ").append(context.getUserName());
            }
            if (context.getRole() != null) {
                prompt.append("\nUser role: ").append(context.getRole());
            }
            if (context.getPoliciesText() != null) {
                prompt.append("\nHotel policies: ").append(context.getPoliciesText());
            }
            if (context.getBookingSummary() != null) {
                prompt.append("\nBooking summary: ").append(context.getBookingSummary());
            }
        }

        return prompt.toString();
    }

    private String trySimpleActions(String message, Long bookingId, Long currentUserIdOrNull) {
        if (bookingId == null || currentUserIdOrNull == null || message == null) {
            return null;
        }

        String lower = message.toLowerCase();
        if (lower.contains("cancel this booking") || lower.contains("cancel booking")) {
            try {
                bookingService.cancelBooking(bookingId, currentUserIdOrNull);
                return "Your booking was successfully cancelled.";
            } catch (RuntimeException ex) {
                return "We could not cancel your booking automatically: " + ex.getMessage();
            }
        }
        return null;
    }

    private String buildOfflineReply(ChatRequest request, Booking booking, String actionResult) {
        StringBuilder reply = new StringBuilder();

        if (actionResult != null && !actionResult.isBlank()) {
            reply.append(actionResult).append(' ');
        }

        reply.append(AI_DOWN_FALLBACK_REPLY).append(' ');
        reply.append(generateRuleBasedReply(request, booking));

        return reply.toString().trim();
    }

    private String generateRuleBasedReply(ChatRequest request, Booking booking) {
        String message = request.getMessage().trim();
        String lower = message.toLowerCase();

        if (booking != null && mentionsBooking(lower)) {
            return formatBookingReply(booking);
        }

        if (lower.contains("check-in") || lower.contains("check in")) {
            return "Check-in starts at 2:00 PM and check-out is at 11:00 AM. "
                    + "If you already have a confirmed booking, you can also use pre-check-in before arrival.";
        }

        if (lower.contains("cancel")) {
            return "Bookings can be cancelled only when allowed by the booking status and cutoff policy. "
                    + "If you share a booking id in the chat request, I can use that booking context for more specific help.";
        }

        if (isSearchLikeMessage(lower, request)) {
            return formatSearchGuidance(request);
        }

        if (lower.contains("payment") || lower.contains("pay")) {
            return "Payments are completed after you create a booking and then call the payment order and verify endpoints. "
                    + "A successful payment moves the booking from PENDING to CONFIRMED.";
        }

        if (lower.contains("hello") || lower.contains("hi") || lower.contains("hey")) {
            return "Hi! I can still help offline with booking status, check-in and cancellation policies, "
                    + "and how to search or book a hotel.";
        }

        return "Try asking about hotel search, booking status, cancellation policy, check-in time, or payments. "
                + "If you include a booking id, I can give booking-specific help.";
    }

    private boolean mentionsBooking(String lower) {
        return lower.contains("booking")
                || lower.contains("status")
                || lower.contains("reservation")
                || lower.contains("check-in")
                || lower.contains("check in");
    }

    private boolean isSearchLikeMessage(String lower, ChatRequest request) {
        return request.getCity() != null
                || request.getCheckInDate() != null
                || request.getCheckOutDate() != null
                || request.getGuests() != null
                || lower.contains("hotel")
                || lower.contains("room")
                || lower.contains("search")
                || lower.contains("find");
    }

    private String formatBookingReply(Booking booking) {
        StringBuilder reply = new StringBuilder();
        reply.append("Your booking at ")
                .append(booking.getHotel().getName())
                .append(", ")
                .append(booking.getHotel().getCity())
                .append(" is currently ")
                .append(booking.getStatus())
                .append(". ");

        reply.append("Stay dates are ")
                .append(booking.getCheckInDate())
                .append(" to ")
                .append(booking.getCheckOutDate())
                .append(" for ")
                .append(booking.getGuests())
                .append(" guest");

        if (booking.getGuests() != 1) {
            reply.append('s');
        }
        reply.append(". ");

        reply.append("Check-in status is ").append(booking.getCheckInStatus()).append(". ");

        if (booking.getStatus().name().equals("PENDING")) {
            reply.append("This usually means payment or confirmation is still pending.");
        } else if (booking.getStatus().name().equals("CONFIRMED")) {
            reply.append("Your reservation is confirmed and ready for your stay.");
        } else if (booking.getStatus().name().equals("CANCELLED")) {
            reply.append("This booking has already been cancelled.");
        }

        return reply.toString().trim();
    }

    private String formatSearchGuidance(ChatRequest request) {
        String city = request.getCity();
        Integer guests = request.getGuests();
        LocalDate checkInDate = request.getCheckInDate();
        LocalDate checkOutDate = request.getCheckOutDate();

        StringBuilder reply = new StringBuilder("I can help you search locally.");

        if (city != null && !city.isBlank()) {
            reply.append(" Try hotels in ").append(city).append('.');
        } else {
            reply.append(" Start by providing a city.");
        }

        if (guests != null) {
            reply.append(" Guests: ").append(guests).append('.');
        }

        if (checkInDate != null && checkOutDate != null) {
            reply.append(" Dates: ").append(checkInDate).append(" to ").append(checkOutDate).append('.');
        }

        reply.append(" You can also call `/api/hotels/search` with city, guests, price range, and room type filters.");
        return reply.toString();
    }

    private void saveChatMessage(String message, String reply, Long userId, Booking booking) {
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setMessage(message);
        chatMessage.setReply(reply);
        chatMessage.setContextBooking(booking);

        User user = null;
        if (userId != null) {
            user = userRepository.findById(userId).orElse(null);
        }
        chatMessage.setUser(user);

        chatMessageRepository.save(chatMessage);
    }
}
