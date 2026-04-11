package com.example.hotelbooking.service;

import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.hotelbooking.config.RazorpayProperties;
import com.example.hotelbooking.dto.payment.CreateOrderResponse;
import com.example.hotelbooking.dto.payment.PaymentStatusResponse;
import com.example.hotelbooking.dto.payment.VerifyPaymentRequest;
import com.example.hotelbooking.entity.Booking;
import com.example.hotelbooking.entity.BookingStatus;
import com.example.hotelbooking.entity.Payment;
import com.example.hotelbooking.entity.PaymentStatus;
import com.example.hotelbooking.exception.BookingNotFoundException;
import com.example.hotelbooking.exception.ForbiddenException;
import com.example.hotelbooking.exception.InvalidSignatureException;
import com.example.hotelbooking.exception.PaymentNotFoundException;
import com.example.hotelbooking.repository.BookingRepository;
import com.example.hotelbooking.repository.PaymentRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayException;

@Service
public class PaymentService {

    private static final String CURRENCY = "INR";
    private static final String PROVIDER = "RAZORPAY";
    private static final BigDecimal PLATFORM_FEE_RATE = new BigDecimal("0.05");

    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;
    private final RazorpayClientService razorpayClientService;
    private final RazorpayProperties razorpayProperties;

    public PaymentService(
            BookingRepository bookingRepository,
            PaymentRepository paymentRepository,
            RazorpayClientService razorpayClientService,
            RazorpayProperties razorpayProperties) {
        this.bookingRepository = bookingRepository;
        this.paymentRepository = paymentRepository;
        this.razorpayClientService = razorpayClientService;
        this.razorpayProperties = razorpayProperties;
    }

    @Transactional
    public CreateOrderResponse createOrder(Long bookingId, Long currentUserId) throws RazorpayException {

        if (bookingId == null) {
            throw new IllegalArgumentException("BookingId is required");
        }

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found"));

        if (!booking.getUser().getId().equals(currentUserId)) {
            throw new ForbiddenException("You are not allowed to pay for this booking");
        }

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new IllegalStateException("Cannot pay for cancelled booking");
        }

        BigDecimal resolvedTotalAmount = resolveTotalAmount(booking);
        if (booking.getTotalAmount() == null || booking.getTotalAmount().compareTo(resolvedTotalAmount) != 0) {
            booking.setTotalAmount(resolvedTotalAmount);
            bookingRepository.save(booking);
        }

        long amountInPaise = resolvedTotalAmount
                .movePointRight(2)
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact();

        Order razorpayOrder = razorpayClientService.createOrder(amountInPaise, CURRENCY);

        String orderId = Objects.toString(razorpayOrder.get("id"), null);

        if (orderId == null) {
            throw new IllegalStateException("Razorpay order creation failed");
        }

        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setProvider(PROVIDER);
        payment.setOrderId(orderId);
        payment.setStatus(PaymentStatus.CREATED);
        payment.setAmount(resolvedTotalAmount);
        payment.setPlatformFeeAmount(BigDecimal.ZERO);
        payment.setAdminPayoutAmount(BigDecimal.ZERO);
        payment.setCreatedAt(LocalDateTime.now());

        paymentRepository.save(payment);

        return new CreateOrderResponse(
                razorpayProperties.getKey().getId(),
                orderId,
                amountInPaise,
                CURRENCY,
                booking.getId());
    }

    private java.math.BigDecimal resolveTotalAmount(Booking booking) {
        if (booking == null
                || booking.getRoom() == null
                || booking.getRoom().getPricePerNight() == null
                || booking.getCheckInDate() == null
                || booking.getCheckOutDate() == null
                || booking.getGuests() <= 0) {
            return java.math.BigDecimal.ZERO;
        }

        long nights = ChronoUnit.DAYS.between(booking.getCheckInDate(), booking.getCheckOutDate());
        if (nights <= 0) {
            return java.math.BigDecimal.ZERO;
        }

        // pricePerNight is treated as per-guest per-night.
        return booking.getRoom().getPricePerNight()
                .multiply(java.math.BigDecimal.valueOf(nights))
                .multiply(java.math.BigDecimal.valueOf(booking.getGuests()));
    }

    public PaymentStatusResponse verifyPayment(VerifyPaymentRequest request, Long currentUserId) {

        if (request == null) {
            throw new IllegalArgumentException("Verify request cannot be null");
        }

        Payment payment = paymentRepository.findByOrderId(request.getOrderId())
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found"));

        Booking booking = payment.getBooking();

        if (!booking.getUser().getId().equals(currentUserId)) {
            throw new ForbiddenException("You are not allowed to verify this payment");
        }

        if (!isValidSignature(request.getOrderId(), request.getPaymentId(), request.getSignature())) {

            payment.setStatus(PaymentStatus.FAILED);
            payment.setPaymentId(request.getPaymentId());
            payment.setSignature(request.getSignature());
            payment.setPlatformFeeAmount(BigDecimal.ZERO);
            payment.setAdminPayoutAmount(BigDecimal.ZERO);
            paymentRepository.save(payment);

            throw new InvalidSignatureException("Invalid Razorpay signature");
        }

        BigDecimal totalAmount = payment.getAmount() != null ? payment.getAmount() : booking.getTotalAmount();
        if (totalAmount == null) {
            totalAmount = BigDecimal.ZERO;
        }

        BigDecimal platformFeeAmount = totalAmount
                .multiply(PLATFORM_FEE_RATE)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal adminPayoutAmount = totalAmount
                .subtract(platformFeeAmount)
                .setScale(2, RoundingMode.HALF_UP);

        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setPaymentId(request.getPaymentId());
        payment.setSignature(request.getSignature());
        payment.setPlatformFeeAmount(platformFeeAmount);
        payment.setAdminPayoutAmount(adminPayoutAmount);

        paymentRepository.save(payment);

        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setUpdatedAt(LocalDateTime.now());

        bookingRepository.save(booking);

        return new PaymentStatusResponse(
                booking.getId(),
                payment.getStatus(),
                booking.getStatus(),
                "Payment verified successfully");
    }

    private boolean isValidSignature(String orderId, String paymentId, String signature) {

        try {

            String payload = orderId + "|" + paymentId;

            String expectedSignature = hmacSha256(payload, razorpayProperties.getKey().getSecret());

            return expectedSignature.equals(signature);

        } catch (Exception e) {
            return false;
        }
    }

    private String hmacSha256(String data, String secret) throws Exception {

        Mac mac = Mac.getInstance("HmacSHA256");

        SecretKeySpec secretKey = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");

        mac.init(secretKey);

        byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));

        StringBuilder hex = new StringBuilder(hash.length * 2);

        for (byte b : hash) {
            hex.append(String.format("%02x", b));
        }

        return hex.toString();
    }
}
