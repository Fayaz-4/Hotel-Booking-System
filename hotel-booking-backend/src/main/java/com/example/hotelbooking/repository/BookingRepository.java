package com.example.hotelbooking.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.hotelbooking.entity.Booking;
import com.example.hotelbooking.entity.BookingStatus;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    /**
     * Get all bookings of a user ordered by newest first
     */
    List<Booking> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Booking> findByHotelIdOrderByCreatedAtDesc(Long hotelId);

    /**
     * Detect overlapping bookings for the same room
     * Used to prevent double booking
     */
    @Query("""
        SELECT b FROM Booking b
        WHERE b.room.id = :roomId
        AND b.status IN :statuses
        AND (b.checkInDate < :checkOutDate AND b.checkOutDate > :checkInDate)
    """)
    List<Booking> findConflictingBookings(
            @Param("roomId") Long roomId,
            @Param("checkInDate") LocalDate checkInDate,
            @Param("checkOutDate") LocalDate checkOutDate,
            @Param("statuses") List<BookingStatus> statuses
    );

    @Query("""
        SELECT COUNT(DISTINCT b.room.id) FROM Booking b
        WHERE b.hotel.id = :hotelId
          AND b.status IN :statuses
          AND :today >= b.checkInDate
          AND :today < b.checkOutDate
    """)
    long countBookedRoomsForDate(
            @Param("hotelId") Long hotelId,
            @Param("statuses") List<BookingStatus> statuses,
            @Param("today") LocalDate today
    );

    @Query("""
        SELECT COUNT(b) FROM Booking b
        WHERE b.hotel.id = :hotelId
          AND b.status IN :statuses
          AND b.createdAt >= :start
          AND b.createdAt < :end
    """)
    long countBookingsCreatedInRange(
            @Param("hotelId") Long hotelId,
            @Param("statuses") List<BookingStatus> statuses,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );
}
