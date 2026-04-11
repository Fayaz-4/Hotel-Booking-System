package com.example.hotelbooking.dto.superadmin;

import java.math.BigDecimal;

/**
 * Super admin dashboard metrics.
 *
 * totalHotels counts only active hotels (isActive = true).
 *
 * Revenue fields are calculated by summing successful payments (PaymentStatus.SUCCESS)
 * over the respective date ranges using {@code Payment.platformFeeAmount}.
 */
public record SuperAdminDashboardStatsDto(
        long totalHotels,
        BigDecimal todayRevenue,
        BigDecimal weeklyRevenue,
        BigDecimal monthlyRevenue
) {
}
