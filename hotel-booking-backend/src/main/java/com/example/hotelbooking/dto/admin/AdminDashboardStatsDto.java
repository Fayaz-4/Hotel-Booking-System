package com.example.hotelbooking.dto.admin;

import java.math.BigDecimal;
import java.util.List;

public record AdminDashboardStatsDto(
        int totalRooms,
        int bookingsToday,
        int bookedRooms,
        int availableRooms,
        BigDecimal revenueToday,
        BigDecimal revenueLast7Days,
        BigDecimal revenueLast30Days,
        List<DailyRevenuePoint> dailyRevenue
) {
}
