package com.example.hotelbooking.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.hotelbooking.entity.Payment;
import com.example.hotelbooking.entity.PaymentStatus;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByOrderId(String orderId);

    @Query("""
        SELECT SUM(p.platformFeeAmount)
        FROM Payment p
        WHERE p.status = :status
          AND p.createdAt >= :start
          AND p.createdAt < :end
    """)
    BigDecimal sumPlatformFeeForDateRange(
            @Param("status") PaymentStatus status,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    @Query("""
        SELECT SUM(p.adminPayoutAmount)
        FROM Payment p
        WHERE p.status = :status
          AND p.booking.hotel.id = :hotelId
          AND p.createdAt >= :start
          AND p.createdAt < :end
    """)
    BigDecimal sumAdminPayoutForHotelAndDateRange(
            @Param("hotelId") Long hotelId,
            @Param("status") PaymentStatus status,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    @Query("""
        SELECT function('date', p.createdAt), SUM(p.adminPayoutAmount)
        FROM Payment p
        WHERE p.status = :status
          AND p.booking.hotel.id = :hotelId
          AND p.createdAt >= :start
          AND p.createdAt < :end
        GROUP BY function('date', p.createdAt)
        ORDER BY function('date', p.createdAt)
    """)
    List<Object[]> findDailyAdminPayoutForHotel(
            @Param("hotelId") Long hotelId,
            @Param("status") PaymentStatus status,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );
}
