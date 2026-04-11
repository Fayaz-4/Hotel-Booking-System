 package com.example.hotelbooking.ai;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

import org.springframework.stereotype.Component;

import com.example.hotelbooking.dto.ai.AiSearchParsedFilters;

@Component
public class AiSearchParser {

    public AiSearchParsedFilters parse(String query) {

        String q = query.toLowerCase();

        AiSearchParsedFilters filters = new AiSearchParsedFilters();

        detectCity(q, filters);
        detectGuests(q, filters);
        detectBudget(q, filters);
        detectRoomType(q, filters);
        detectDates(q, filters);

        return filters;
    }

    private void detectCity(String q, AiSearchParsedFilters filters) {

        if (q.contains("mumbai")) filters.setCity("Mumbai");
        if (q.contains("chennai")) filters.setCity("Chennai");
        if (q.contains("hyderabad")) filters.setCity("Hyderabad");
        if (q.contains("bangalore")) filters.setCity("Bangalore");
        if (q.contains("delhi")) filters.setCity("Delhi");
    }

    private void detectGuests(String q, AiSearchParsedFilters filters) {

        if (q.contains("1 guest") || q.contains("1 adult"))
            filters.setGuests(1);

        if (q.contains("2 guests") || q.contains("2 adults"))
            filters.setGuests(2);

        if (q.contains("3 guests") || q.contains("3 adults"))
            filters.setGuests(3);

        if (q.contains("4 guests") || q.contains("4 adults"))
            filters.setGuests(4);
    }

    private void detectBudget(String q, AiSearchParsedFilters filters) {

        if (q.contains("under 1000"))
            filters.setMaxPrice(new BigDecimal("1000"));

        if (q.contains("under 2000"))
            filters.setMaxPrice(new BigDecimal("2000"));

        if (q.contains("under 3000"))
            filters.setMaxPrice(new BigDecimal("3000"));

        if (q.contains("under 5000"))
            filters.setMaxPrice(new BigDecimal("5000"));
    }

    private void detectRoomType(String q, AiSearchParsedFilters filters) {

        if (q.contains("deluxe"))
            filters.setRoomType("DELUXE");

        if (q.contains("suite"))
            filters.setRoomType("SUITE");

        if (q.contains("standard"))
            filters.setRoomType("STANDARD");
    }

    private void detectDates(String q, AiSearchParsedFilters filters) {

        if (q.contains("next weekend")) {

            LocalDate nextSaturday = LocalDate.now()
                    .with(TemporalAdjusters.next(DayOfWeek.SATURDAY));

            filters.setCheckIn(nextSaturday);
            filters.setCheckOut(nextSaturday.plusDays(2));
        }

        if (q.contains("tomorrow")) {

            filters.setCheckIn(LocalDate.now().plusDays(1));
            filters.setCheckOut(LocalDate.now().plusDays(2));
        }

        if (q.contains("tonight")) {

            filters.setCheckIn(LocalDate.now());
            filters.setCheckOut(LocalDate.now().plusDays(1));
        }
    }
}