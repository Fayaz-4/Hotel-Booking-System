package com.example.hotelbooking.dto.admin;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record AdminBookingSummaryDto(
        Long id,
        String guestName,
        String guestEmail,
        String hotelName,
        String roomType,
        String roomNumber,
        LocalDate checkInDate,
        LocalDate checkOutDate,
        Integer guests,
        String bookingStatus,
        String paymentStatus,
        String paymentOrderId,
        String paymentId,
        BigDecimal totalAmount,
        LocalDateTime bookedAt
) {
}
