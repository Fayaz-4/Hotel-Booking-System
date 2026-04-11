package com.example.hotelbooking.dto.admin;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.sql.Date;

public record DailyRevenuePoint(
        LocalDate date,
        BigDecimal amount
) {
    public DailyRevenuePoint(Date date, BigDecimal amount) {
        this(date != null ? date.toLocalDate() : null, amount);
    }

    public DailyRevenuePoint(LocalDateTime dateTime, BigDecimal amount) {
        this(dateTime != null ? dateTime.toLocalDate() : null, amount);
    }

    public DailyRevenuePoint(Object date, BigDecimal amount) {
        this(toLocalDate(date), amount);
    }

    private static LocalDate toLocalDate(Object date) {
        if (date == null) {
            return null;
        }
        if (date instanceof LocalDate localDate) {
            return localDate;
        }
        if (date instanceof Date sqlDate) {
            return sqlDate.toLocalDate();
        }
        if (date instanceof LocalDateTime dateTime) {
            return dateTime.toLocalDate();
        }
        if (date instanceof java.util.Date utilDate) {
            return new java.sql.Date(utilDate.getTime()).toLocalDate();
        }
        return null;
    }
}
