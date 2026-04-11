 package com.example.hotelbooking.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.hotelbooking.dto.booking.BookingResponse;
import com.example.hotelbooking.dto.booking.BookingSummaryDto;
import com.example.hotelbooking.dto.booking.CreateBookingRequest;
import com.example.hotelbooking.entity.Booking;
import com.example.hotelbooking.entity.BookingStatus;
import com.example.hotelbooking.entity.CheckInStatus;
import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.entity.Room;
import com.example.hotelbooking.entity.RoomImage;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.exception.BookingConflictException;
import com.example.hotelbooking.exception.BookingNotFoundException;
import com.example.hotelbooking.exception.ForbiddenException;
import com.example.hotelbooking.exception.HotelNotFoundException;
import com.example.hotelbooking.exception.RoomNotFoundException;
import com.example.hotelbooking.repository.BookingRepository;
import com.example.hotelbooking.repository.HotelRepository;
import com.example.hotelbooking.repository.RoomRepository;

@Service
@Transactional
public class BookingService {

    private final BookingRepository bookingRepository;
    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;

    public BookingService(BookingRepository bookingRepository,
            HotelRepository hotelRepository,
            RoomRepository roomRepository) {
        this.bookingRepository = bookingRepository;
        this.hotelRepository = hotelRepository;
        this.roomRepository = roomRepository;
    }

    public BookingResponse createBooking(CreateBookingRequest request, User currentUser) {

        Long hotelId = Objects.requireNonNull(request.getHotelId(), "hotelId is required");
        Long roomId = Objects.requireNonNull(request.getRoomId(), "roomId is required");

        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new HotelNotFoundException("Hotel not found"));

        if (!hotel.isActive()) {
            throw new HotelNotFoundException("Hotel is not active");
        }

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RoomNotFoundException("Room not found"));

        if (!room.isActive()) {
            throw new RoomNotFoundException("Room is not active");
        }

        // Validate room belongs to hotel
        if (!room.getHotel().getId().equals(hotel.getId())) {
            throw new BookingConflictException("Selected room does not belong to the specified hotel");
        }

        // Validate dates
        if (request.getCheckInDate().isAfter(request.getCheckOutDate())
                || request.getCheckInDate().isEqual(request.getCheckOutDate())) {
            throw new BookingConflictException("Check-in date must be before check-out date");
        }

        if (request.getCheckInDate().isBefore(LocalDate.now())) {
            throw new BookingConflictException("Check-in date cannot be in the past");
        }

        // Validate guests
        Integer guests = Objects.requireNonNull(request.getGuests(), "guests is required");
        if (guests <= 0) {
            throw new BookingConflictException("Guests must be greater than zero");
        }
        if (room.getCapacity() != null && guests > room.getCapacity()) {
            throw new BookingConflictException("Guests exceed the room capacity");
        }

        // Check room availability
        List<BookingStatus> conflictingStatuses = List.of(
                BookingStatus.PENDING,
                BookingStatus.CONFIRMED,
                BookingStatus.CHECKED_IN);

        List<Booking> conflictingBookings = bookingRepository.findConflictingBookings(
                room.getId(),
                request.getCheckInDate(),
                request.getCheckOutDate(),
                conflictingStatuses
        );

        if (!conflictingBookings.isEmpty()) {
            throw new BookingConflictException("Room is not available for the selected dates");
        }

        BigDecimal totalAmount = calculateTotalAmount(room, request.getCheckInDate(), request.getCheckOutDate(), guests);

        Booking booking = new Booking();
        booking.setUser(currentUser);
        booking.setHotel(hotel);
        booking.setRoom(room);
        booking.setCheckInDate(request.getCheckInDate());
        booking.setCheckOutDate(request.getCheckOutDate());
        booking.setGuests(guests);
        booking.setStatus(BookingStatus.PENDING);
        booking.setCheckInStatus(CheckInStatus.NOT_CHECKED_IN);
        booking.setTotalAmount(totalAmount);
        booking.setCreatedAt(LocalDateTime.now());
        booking.setUpdatedAt(LocalDateTime.now());

        Booking savedBooking = bookingRepository.save(booking);

        return mapToBookingResponse(savedBooking);
    }

    public List<BookingSummaryDto> getBookingsForCurrentUser(Long userId) {
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::mapToBookingSummaryDto)
                .collect(Collectors.toList());
    }

    public BookingResponse getBookingByIdForCurrentUser(long bookingId, long userId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found"));

        if (!booking.getUser().getId().equals(userId)) {
            throw new ForbiddenException("You are not authorized to view this booking");
        }

        return mapToBookingResponse(booking);
    }

    public void cancelBooking(long bookingId, long userId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found"));

        if (!booking.getUser().getId().equals(userId)) {
            throw new ForbiddenException("You are not authorized to cancel this booking");
        }

        if (booking.getCheckInDate().isBefore(LocalDate.now().plusDays(1))) {
            throw new BookingConflictException("Booking cannot be cancelled within 24 hours of check-in");
        }

        if (booking.getStatus() != BookingStatus.PENDING &&
                booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BookingConflictException("Booking cannot be cancelled");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        booking.setUpdatedAt(LocalDateTime.now());

        bookingRepository.save(booking);
    }

    public void preCheckIn(long bookingId, long userId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found"));

        if (!booking.getUser().getId().equals(userId)) {
            throw new ForbiddenException("You are not authorized to pre-check-in for this booking");
        }

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new IllegalStateException("Booking must be confirmed to pre-check-in");
        }

        if (LocalDate.now().isAfter(booking.getCheckInDate())) {
            throw new IllegalStateException("Pre-check-in only allowed before check-in date");
        }

        booking.setCheckInStatus(CheckInStatus.PRE_CHECKED_IN);
        booking.setPreCheckInTime(LocalDateTime.now());

        bookingRepository.save(booking);
    }

    public void checkIn(long bookingId, long userId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found"));

        if (!booking.getUser().getId().equals(userId)) {
            throw new ForbiddenException("You are not authorized to check-in for this booking");
        }

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new IllegalStateException("Booking must be confirmed to check-in");
        }

        if (LocalDate.now().isBefore(booking.getCheckInDate())) {
            throw new IllegalStateException("Check-in allowed only on or after check-in date");
        }

        booking.setCheckInStatus(CheckInStatus.CHECKED_IN);
        booking.setActualCheckInTime(LocalDateTime.now());
        booking.setStatus(BookingStatus.CHECKED_IN);

        bookingRepository.save(booking);
    }

    public void checkOut(long bookingId, long userId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found"));

        if (!booking.getUser().getId().equals(userId)) {
            throw new ForbiddenException("You are not authorized to check-out for this booking");
        }

        if (booking.getStatus() != BookingStatus.CHECKED_IN) {
            throw new IllegalStateException("Booking must be checked-in to check-out");
        }

        if (LocalDate.now().isBefore(booking.getCheckInDate())) {
            throw new IllegalStateException("Check-out is not allowed before the check-in date");
        }

        booking.setStatus(BookingStatus.COMPLETED);
        booking.setUpdatedAt(LocalDateTime.now());

        bookingRepository.save(booking);
    }

    private BookingResponse mapToBookingResponse(Booking booking) {
        BigDecimal totalAmount = calculateTotalAmount(
                booking.getRoom(),
                booking.getCheckInDate(),
                booking.getCheckOutDate(),
                booking.getGuests());

        return new BookingResponse(
                booking.getId(),
                booking.getHotel().getId(),
                booking.getHotel().getName(),
                booking.getRoom().getId(),
                booking.getRoom().getRoomType().name(),
                booking.getCheckInDate(),
                booking.getCheckOutDate(),
                booking.getGuests(),
                booking.getStatus(),
                booking.getCheckInStatus(),
                totalAmount
        );
    }

    private BookingSummaryDto mapToBookingSummaryDto(Booking booking) {
        String primaryImageUrl = null;
        String secondaryImageUrl = null;

        if (booking.getRoom() != null && booking.getRoom().getImages() != null && !booking.getRoom().getImages().isEmpty()) {
            List<RoomImage> images = booking.getRoom().getImages();
            RoomImage primary = images.stream()
                    .filter(img -> img != null && img.isPrimary())
                    .findFirst()
                    .orElse(images.get(0));

            if (primary != null) {
                primaryImageUrl = primary.getUrl();
            }

            RoomImage secondary = images.stream()
                    .filter(img -> img != null && primary != null && img.getId() != null && !img.getId().equals(primary.getId()))
                    .findFirst()
                    .orElse(null);

            if (secondary != null) {
                secondaryImageUrl = secondary.getUrl();
            }
        }

        if (primaryImageUrl == null) {
            primaryImageUrl = booking.getHotel() != null ? booking.getHotel().getImageUrl() : null;
        }

        BigDecimal totalAmount = calculateTotalAmount(
                booking.getRoom(),
                booking.getCheckInDate(),
                booking.getCheckOutDate(),
                booking.getGuests());

        return new BookingSummaryDto(
                booking.getId(),
                booking.getHotel().getId(),
                booking.getHotel().getName(),
                booking.getRoom() != null && booking.getRoom().getRoomType() != null ? booking.getRoom().getRoomType().name() : null,
                primaryImageUrl,
                secondaryImageUrl,
                booking.getCheckInDate(),
                booking.getCheckOutDate(),
                booking.getStatus(),
                totalAmount
        );
    }

    private BigDecimal calculateTotalAmount(Room room, LocalDate checkInDate, LocalDate checkOutDate, int guests) {
        if (room == null || room.getPricePerNight() == null || checkInDate == null || checkOutDate == null || guests <= 0) {
            return BigDecimal.ZERO;
        }

        long nights = ChronoUnit.DAYS.between(checkInDate, checkOutDate);
        if (nights <= 0) {
            return BigDecimal.ZERO;
        }

        // pricePerNight is treated as per-guest per-night.
        return room.getPricePerNight()
                .multiply(BigDecimal.valueOf(nights))
                .multiply(BigDecimal.valueOf(guests));
    }
}
