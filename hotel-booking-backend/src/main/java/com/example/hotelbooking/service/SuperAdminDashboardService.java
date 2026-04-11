package com.example.hotelbooking.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.hotelbooking.dto.superadmin.SuperAdminDashboardStatsDto;
import com.example.hotelbooking.entity.PaymentStatus;
import com.example.hotelbooking.repository.HotelRepository;
import com.example.hotelbooking.repository.PaymentRepository;

@Service
@Transactional(readOnly = true)
public class SuperAdminDashboardService {

    private final HotelRepository hotelRepository;
    private final PaymentRepository paymentRepository;

    public SuperAdminDashboardService(HotelRepository hotelRepository, PaymentRepository paymentRepository) {
        this.hotelRepository = hotelRepository;
        this.paymentRepository = paymentRepository;
    }

    public SuperAdminDashboardStatsDto getDashboardStats() {
        LocalDate today = LocalDate.now();

        LocalDateTime startToday = today.atStartOfDay();
        LocalDateTime endExclusive = today.plusDays(1).atStartOfDay();

        LocalDate start7 = today.minusDays(6);
        LocalDateTime start7DateTime = start7.atStartOfDay();

        LocalDate startMonth = today.withDayOfMonth(1);
        LocalDateTime startMonthDateTime = startMonth.atStartOfDay();

        long totalHotels = hotelRepository.countByIsActiveTrue();

        BigDecimal todayRevenue = defaultAmount(
                paymentRepository.sumPlatformFeeForDateRange(PaymentStatus.SUCCESS, startToday, endExclusive));
        BigDecimal weeklyRevenue = defaultAmount(
                paymentRepository.sumPlatformFeeForDateRange(PaymentStatus.SUCCESS, start7DateTime, endExclusive));
        BigDecimal monthlyRevenue = defaultAmount(
                paymentRepository.sumPlatformFeeForDateRange(PaymentStatus.SUCCESS, startMonthDateTime, endExclusive));

        return new SuperAdminDashboardStatsDto(totalHotels, todayRevenue, weeklyRevenue, monthlyRevenue);
    }

    private BigDecimal defaultAmount(BigDecimal amount) {
        return amount == null ? BigDecimal.ZERO : amount;
    }
}
