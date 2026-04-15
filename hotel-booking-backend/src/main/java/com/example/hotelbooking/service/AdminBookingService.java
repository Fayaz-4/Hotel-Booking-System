package com.example.hotelbooking.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.hotelbooking.dto.admin.AdminBookingSummaryDto;
import com.example.hotelbooking.entity.Booking;
import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.entity.Payment;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.repository.BookingRepository;

@Service
@Transactional(readOnly = true)
public class AdminBookingService {

    private final AdminHotelService adminHotelService;
    private final BookingRepository bookingRepository;

    public AdminBookingService(AdminHotelService adminHotelService, BookingRepository bookingRepository) {
        this.adminHotelService = adminHotelService;
        this.bookingRepository = bookingRepository;
    }

    public List<AdminBookingSummaryDto> getBookingsForAdmin(User admin) {
        Hotel hotel = adminHotelService.getHotelForAdmin(admin);
        return bookingRepository.findByHotelIdOrderByCreatedAtDesc(hotel.getId())
                .stream()
                .map(this::mapToAdminBookingSummary)
                .collect(Collectors.toList());
    }

    private AdminBookingSummaryDto mapToAdminBookingSummary(Booking booking) {
        Payment latestPayment = booking.getPayments() == null || booking.getPayments().isEmpty()
                ? null
                : booking.getPayments().stream()
                        .filter(payment -> payment != null)
                        .sorted((left, right) -> {
                            if (left.getCreatedAt() == null && right.getCreatedAt() == null) {
                                return 0;
                            }
                            if (left.getCreatedAt() == null) {
                                return 1;
                            }
                            if (right.getCreatedAt() == null) {
                                return -1;
                            }
                            return right.getCreatedAt().compareTo(left.getCreatedAt());
                        })
                        .findFirst()
                        .orElse(null);

        return new AdminBookingSummaryDto(
                booking.getId(),
                booking.getUser() != null ? booking.getUser().getName() : null,
                booking.getUser() != null ? booking.getUser().getEmail() : null,
                booking.getHotel() != null ? booking.getHotel().getName() : null,
                booking.getRoom() != null && booking.getRoom().getRoomType() != null
                        ? booking.getRoom().getRoomType().name()
                        : null,
                booking.getRoom() != null ? booking.getRoom().getRoomNumber() : null,
                booking.getCheckInDate(),
                booking.getCheckOutDate(),
                booking.getGuests(),
                booking.getStatus() != null ? booking.getStatus().name() : null,
                latestPayment != null && latestPayment.getStatus() != null ? latestPayment.getStatus().name() : "NOT_PAID",
                latestPayment != null ? latestPayment.getOrderId() : null,
                latestPayment != null ? latestPayment.getPaymentId() : null,
                booking.getTotalAmount(),
                booking.getCreatedAt());
    }
}
