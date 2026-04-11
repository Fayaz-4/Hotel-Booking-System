package com.example.hotelbooking.service;

import java.time.Duration;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.hotelbooking.config.AiProperties;
import com.example.hotelbooking.dto.ai.AiSearchParsedFilters;
import com.example.hotelbooking.dto.hotel.HotelSearchResultDto;
import com.example.hotelbooking.dto.hotel.RoomSummaryDto;
import com.example.hotelbooking.entity.BookingStatus;
import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.entity.HotelCategory;
import com.example.hotelbooking.entity.Room;
import com.example.hotelbooking.ai.client.GroqAiClient;
import com.example.hotelbooking.ai.client.GroqAiClient.GroqOptions;
import com.example.hotelbooking.ai.client.GroqAiClient.Message;
import com.example.hotelbooking.repository.BookingRepository;
import com.example.hotelbooking.repository.HotelRepository;
import com.example.hotelbooking.repository.RoomRepository;
import com.example.hotelbooking.service.ai.RuleBasedSearchParser;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class AiSearchService {

    private static final Logger log = LoggerFactory.getLogger(AiSearchService.class);

    private static final int MAX_HOTELS_WITHOUT_CITY = 200;

    private static final List<BookingStatus> AVAILABILITY_BLOCKING_STATUSES = List.of(
            BookingStatus.PENDING,
            BookingStatus.CONFIRMED,
            BookingStatus.CHECKED_IN);

    private static final String SYSTEM_PROMPT = """
            You are a strict JSON extractor for hotel search queries.
            Return ONLY valid JSON, no markdown, no explanation.
            Fields:
            - city: string or null
            - roomType: string or null (must be one of: SINGLE, DOUBLE, FAMILY, SUITE)
            - guests: number or null
            - maxPrice: number or null (per night budget)
            - checkIn: string or null in YYYY-MM-DD
            - checkOut: string or null in YYYY-MM-DD
            If a field is unknown, use null.
            """;

    private final GroqAiClient groqAiClient;
    private final RuleBasedSearchParser fallbackParser;
    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;
    private final AiProperties aiProperties;
    private final ObjectMapper objectMapper;

    public AiSearchService(
            GroqAiClient groqAiClient,
            RuleBasedSearchParser fallbackParser,
            HotelRepository hotelRepository,
            RoomRepository roomRepository,
            BookingRepository bookingRepository,
            AiProperties aiProperties,
            ObjectMapper objectMapper) {
        this.groqAiClient = groqAiClient;
        this.fallbackParser = fallbackParser;
        this.hotelRepository = hotelRepository;
        this.roomRepository = roomRepository;
        this.bookingRepository = bookingRepository;
        this.aiProperties = aiProperties;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public List<Hotel> searchHotels(String query) {

        AiSearchParsedFilters filters = parseWithAiOrFallback(query);
        return searchHotels(filters);
    }

    @Transactional(readOnly = true)
    public List<HotelSearchResultDto> searchWithAi(String query) {
        AiSearchParsedFilters filters = parseWithAiOrFallback(query);
        return searchHotels(filters).stream()
                .map(hotel -> mapToSearchResult(hotel, filters))
                .collect(Collectors.toList());
    }

    private List<Hotel> searchHotels(AiSearchParsedFilters filters) {
        List<Hotel> hotels = resolveHotelCandidates(filters);
        return hotels.stream()
                .filter(hotel -> hasMatchingRoom(hotel, filters))
                .collect(Collectors.toList());
    }

    private List<Hotel> resolveHotelCandidates(AiSearchParsedFilters filters) {
        String city = filters.getCity();
        if (city != null && !city.isBlank()) {
            return hotelRepository.findByCityIgnoreCaseAndIsActiveTrue(city.trim());
        }

        // Safety cap: searching across all cities can be expensive as the dataset grows.
        // This v1 implementation returns up to a fixed limit of active hotels.
        return hotelRepository.findByIsActiveTrue(
                PageRequest.of(0, MAX_HOTELS_WITHOUT_CITY, Sort.by(Sort.Direction.DESC, "rating")))
                .stream()
                .sorted(Comparator.comparing(Hotel::getRating, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .collect(Collectors.toList());
    }

    private AiSearchParsedFilters parseWithAiOrFallback(String query) {
        AiSearchParsedFilters filters = null;

        try {
            double temperature = aiProperties.getTemperatureSearch() != null
                    ? aiProperties.getTemperatureSearch()
                    : 0.1d;
            int maxTokens = aiProperties.getMaxTokensSearch() != null
                    ? aiProperties.getMaxTokensSearch()
                    : 250;

            List<Message> messages = List.of(
                    new Message("system", SYSTEM_PROMPT),
                    new Message("user", query));

            GroqOptions options = new GroqOptions(
                    null,
                    temperature,
                    maxTokens,
                    Duration.ofSeconds(10));

            String json = groqAiClient.complete(messages, options);
            filters = objectMapper.readValue(json, AiSearchParsedFilters.class);
        } catch (Exception e) {
            log.warn("AI search parsing failed; falling back to rule-based parser", e);
        }

        if (filters == null) {
            filters = fallbackParser.parse(query);
        }

        if (filters.getCity() != null && filters.getCity().isBlank()) {
            filters.setCity(null);
        }

        if (filters.getGuests() != null && filters.getGuests() < 1) {
            filters.setGuests(1);
        }

        return filters;
    }

    private boolean hasMatchingRoom(Hotel hotel, AiSearchParsedFilters filters) {

        List<Room> rooms = roomRepository.findByHotelIdAndIsActiveTrue(hotel.getId());
        boolean applyAvailabilityFilter = shouldApplyAvailabilityFilter(filters.getCheckIn(), filters.getCheckOut());

        return rooms.stream().anyMatch(room -> {

            boolean capacityOk = filters.getGuests() == null
                    || room.getCapacity() >= filters.getGuests();

            boolean priceOk = filters.getMaxPrice() == null
                    || room.getPricePerNight().compareTo(filters.getMaxPrice()) <= 0;

            boolean roomTypeOk = filters.getRoomType() == null
                    || room.getRoomType().name().equalsIgnoreCase(filters.getRoomType());

            boolean availabilityOk = !applyAvailabilityFilter
                    || isRoomAvailableForStay(room.getId(), filters.getCheckIn(), filters.getCheckOut());

            return capacityOk && priceOk && roomTypeOk && availabilityOk;
        });
    }

    private HotelSearchResultDto mapToSearchResult(Hotel hotel, AiSearchParsedFilters filters) {
        boolean applyAvailabilityFilter = shouldApplyAvailabilityFilter(filters.getCheckIn(), filters.getCheckOut());
        List<RoomSummaryDto> rooms = roomRepository.findByHotelIdAndIsActiveTrue(hotel.getId()).stream()
                .filter(room -> filters.getGuests() == null || room.getCapacity() >= filters.getGuests())
                .filter(room -> filters.getMaxPrice() == null || room.getPricePerNight().compareTo(filters.getMaxPrice()) <= 0)
                .filter(room -> filters.getRoomType() == null
                        || room.getRoomType().name().equalsIgnoreCase(filters.getRoomType()))
                .filter(room -> !applyAvailabilityFilter
                        || isRoomAvailableForStay(room.getId(), filters.getCheckIn(), filters.getCheckOut()))
                .map(room -> new RoomSummaryDto(
                        room.getId(),
                        room.getRoomType(),
                        room.getCapacity(),
                        room.getPricePerNight()))
                .collect(Collectors.toList());

        List<String> categoryNames = hotel.getCategories().stream()
                .map(HotelCategory::name)
                .collect(Collectors.toList());

        return new HotelSearchResultDto(
                hotel.getId(),
                hotel.getName(),
                hotel.getCity(),
                hotel.getAddress(),
                hotel.getRating(),
                hotel.getImageUrl(),
                rooms,
                categoryNames);
    }

    private boolean shouldApplyAvailabilityFilter(LocalDate checkIn, LocalDate checkOut) {
        return checkIn != null && checkOut != null && checkOut.isAfter(checkIn);
    }

    private boolean isRoomAvailableForStay(Long roomId, LocalDate checkIn, LocalDate checkOut) {
        return bookingRepository.findConflictingBookings(roomId, checkIn, checkOut, AVAILABILITY_BLOCKING_STATUSES).isEmpty();
    }
}
