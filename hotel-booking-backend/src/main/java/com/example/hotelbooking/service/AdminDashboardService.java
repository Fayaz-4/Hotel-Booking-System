package com.example.hotelbooking.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.hotelbooking.dto.admin.AdminDashboardStatsDto;
import com.example.hotelbooking.dto.admin.DailyRevenuePoint;
import com.example.hotelbooking.entity.BookingStatus;
import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.entity.PaymentStatus;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.repository.BookingRepository;
import com.example.hotelbooking.repository.PaymentRepository;
import com.example.hotelbooking.repository.RoomRepository;

@Service
@Transactional(readOnly = true)
public class AdminDashboardService {

    private static final List<BookingStatus> ACTIVE_BOOKING_STATUSES = List.copyOf(
            EnumSet.of(BookingStatus.PENDING, BookingStatus.CONFIRMED, BookingStatus.CHECKED_IN));

    private final AdminHotelService adminHotelService;
    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;

    public AdminDashboardService(
            AdminHotelService adminHotelService,
            RoomRepository roomRepository,
            BookingRepository bookingRepository,
            PaymentRepository paymentRepository) {
        this.adminHotelService = adminHotelService;
        this.roomRepository = roomRepository;
        this.bookingRepository = bookingRepository;
        this.paymentRepository = paymentRepository;
    }

    public AdminDashboardStatsDto getDashboardStats(User admin) {
        Hotel hotel = adminHotelService.getHotelForAdmin(admin);
        Long hotelId = hotel.getId();

        LocalDate today = LocalDate.now();
        LocalDate start7 = today.minusDays(6);
        LocalDate start30 = today.minusDays(29);
        LocalDateTime startToday = today.atStartOfDay();
        LocalDateTime start7DateTime = start7.atStartOfDay();
        LocalDateTime start30DateTime = start30.atStartOfDay();
        LocalDateTime endExclusive = today.plusDays(1).atStartOfDay();

        long totalRooms = roomRepository.countByHotelId(hotelId);
        long bookingsToday = bookingRepository.countBookingsCreatedInRange(
                hotelId,
                ACTIVE_BOOKING_STATUSES,
                startToday,
                endExclusive);
        long bookedRooms = bookingRepository.countBookedRoomsForDate(hotelId, ACTIVE_BOOKING_STATUSES, today);
        long availableRooms = Math.max(0, totalRooms - bookedRooms);

        BigDecimal revenueToday = defaultAmount(
                paymentRepository.sumAdminPayoutForHotelAndDateRange(
                        hotelId, PaymentStatus.SUCCESS, startToday, endExclusive));
        BigDecimal revenueLast7Days = defaultAmount(
                paymentRepository.sumAdminPayoutForHotelAndDateRange(
                        hotelId, PaymentStatus.SUCCESS, start7DateTime, endExclusive));
        BigDecimal revenueLast30Days = defaultAmount(
                paymentRepository.sumAdminPayoutForHotelAndDateRange(
                        hotelId, PaymentStatus.SUCCESS, start30DateTime, endExclusive));

        List<DailyRevenuePoint> dailyRevenue = buildDailyRevenue(
                paymentRepository.findDailyAdminPayoutForHotel(
                        hotelId, PaymentStatus.SUCCESS, start30DateTime, endExclusive),
                start30,
                30);

        return new AdminDashboardStatsDto(
                (int) totalRooms,
                (int) bookingsToday,
                (int) bookedRooms,
                (int) availableRooms,
                revenueToday,
                revenueLast7Days,
                revenueLast30Days,
                dailyRevenue);
    }

    private BigDecimal defaultAmount(BigDecimal amount) {
        return amount == null ? BigDecimal.ZERO : amount;
    }

    private List<DailyRevenuePoint> buildDailyRevenue(
            List<Object[]> rawPoints,
            LocalDate startDate,
            int days) {
        Map<LocalDate, BigDecimal> revenueMap = rawPoints.stream()
                .filter(row -> row != null && row.length >= 2)
                .map(row -> new DailyRevenuePoint(row[0], defaultAmount((BigDecimal) row[1])))
                .filter(point -> point.date() != null)
                .collect(Collectors.toMap(DailyRevenuePoint::date, DailyRevenuePoint::amount));

        List<DailyRevenuePoint> output = new ArrayList<>(days);
        for (int i = 0; i < days; i++) {
            LocalDate date = startDate.plusDays(i);
            BigDecimal amount = revenueMap.getOrDefault(date, BigDecimal.ZERO);
            output.add(new DailyRevenuePoint(date, defaultAmount(amount)));
        }
        return output;
    }
}
