package com.example.hotelbooking.controller;

import java.util.List;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.hotelbooking.dto.booking.BookingResponse;
import com.example.hotelbooking.dto.booking.BookingSummaryDto;
import com.example.hotelbooking.dto.booking.CreateBookingRequest;
import com.example.hotelbooking.exception.InvalidTokenException;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.exception.UserNotFoundException;
import com.example.hotelbooking.repository.UserRepository;
import com.example.hotelbooking.security.JwtService;
import com.example.hotelbooking.service.BookingService;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final JwtService jwtService;
    private final UserRepository userRepository;

    public BookingController(BookingService bookingService, JwtService jwtService, UserRepository userRepository) {
        this.bookingService = bookingService;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    // Create a booking
    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(
            @RequestBody CreateBookingRequest request,
            @RequestHeader("Authorization") String token) {

        long currentUserId = getCurrentUserId(token);
        User currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        BookingResponse response = bookingService.createBooking(request, currentUser);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get bookings of logged-in user
    @GetMapping("/me")
    public ResponseEntity<List<BookingSummaryDto>> getMyBookings(@RequestHeader("Authorization") String token) {

        long currentUserId = getCurrentUserId(token);
        List<BookingSummaryDto> bookings =
                bookingService.getBookingsForCurrentUser(currentUserId);

        return ResponseEntity.ok(bookings);
    }

    // Get booking by ID
    @GetMapping("/{id}")
    public ResponseEntity<BookingResponse> getBookingById(
            @PathVariable long id,
            @RequestHeader("Authorization") String token) {

        long currentUserId = getCurrentUserId(token);

        BookingResponse booking =
                bookingService.getBookingByIdForCurrentUser(id, currentUserId);

        return ResponseEntity.ok(booking);
    }

    // Cancel booking
    @PostMapping("/{id}/cancel")
    public ResponseEntity<Void> cancelBooking(
            @PathVariable long id,
            @RequestHeader("Authorization") String token) {

        long currentUserId = getCurrentUserId(token);

        bookingService.cancelBooking(id, currentUserId);

        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/pre-check-in")
    public ResponseEntity<Void> preCheckIn(
            @PathVariable long id,
            @RequestHeader("Authorization") String token) {

        long currentUserId = getCurrentUserId(token);

        bookingService.preCheckIn(id, currentUserId);

        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/check-in")
    public ResponseEntity<Void> checkIn(
            @PathVariable long id,
            @RequestHeader("Authorization") String token) {

        long currentUserId = getCurrentUserId(token);

        bookingService.checkIn(id, currentUserId);

        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/check-out")
    public ResponseEntity<Void> checkOut(
            @PathVariable long id,
            @RequestHeader("Authorization") String token) {

        long currentUserId = getCurrentUserId(token);

        bookingService.checkOut(id, currentUserId);

        return ResponseEntity.ok().build();
    }

    // Extract current user ID from JWT token
    private long getCurrentUserId(String token) {
        Objects.requireNonNull(token, "Authorization token is required");
        if (!token.startsWith("Bearer ") || token.length() <= 7) {
            throw new UserNotFoundException("User not authenticated");
        }
        String actualToken = token.substring(7); // "Bearer "
        Long userId = jwtService.getUserIdFromToken(actualToken);
        if (userId == null) {
            throw new InvalidTokenException("User id not present in token");
        }
        return userId;
    }
}
