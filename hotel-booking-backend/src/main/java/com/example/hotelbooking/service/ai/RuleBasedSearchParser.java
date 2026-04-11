package com.example.hotelbooking.service.ai;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

import com.example.hotelbooking.dto.ai.AiSearchParsedFilters;

@Component
public class RuleBasedSearchParser {

    /**
     * Keyword-based parser used when AI extraction is unavailable.
     * Note: date extraction supports ISO-8601 dates only (YYYY-MM-DD).
     */

    private static final Pattern GUESTS_PATTERN = Pattern.compile(
            "\\b(?:for|with)?\\s*(\\d{1,2})\\s*(?:guests?|adults?|people|persons)\\b",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern GUESTS_PREFIX_PATTERN = Pattern.compile(
            "\\b(?:guests?|adults?|people|persons)\\s*(?:=|:)?\\s*(\\d{1,2})\\b",
            Pattern.CASE_INSENSITIVE);

    private static final Pattern BUDGET_K_PATTERN = Pattern.compile(
            "\\b(?:under|below|upto|up\\s*to|less\\s*than|max(?:imum)?|budget|within)\\s*(?:per\\s*night\\s*)?(?:\u20B9|rs\\.?|inr)?\\s*(\\d{1,3}(?:\\.\\d+)?)\\s*k\\b",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern BUDGET_PATTERN = Pattern.compile(
            "\\b(?:under|below|upto|up\\s*to|less\\s*than|max(?:imum)?|budget|within)\\s*(?:per\\s*night\\s*)?(?:\u20B9|rs\\.?|inr)?\\s*([0-9]{1,3}(?:,[0-9]{3})*|[0-9]{3,7})\\b",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern CURRENCY_AMOUNT_PATTERN = Pattern.compile(
            "\\b(?:\u20B9|rs\\.?|inr)\\s*([0-9]{1,3}(?:,[0-9]{3})*|[0-9]{3,7})\\b",
            Pattern.CASE_INSENSITIVE);

    private static final Pattern ISO_DATE_PATTERN = Pattern.compile("\\b\\d{4}-\\d{2}-\\d{2}\\b");
    private static final Pattern DATE_RANGE_PATTERN = Pattern.compile(
            "\\b(?:from|between)\\s*(\\d{4}-\\d{2}-\\d{2})\\s*(?:to|and|until|till)\\s*(\\d{4}-\\d{2}-\\d{2})\\b",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern CHECK_IN_PATTERN = Pattern.compile(
            "\\b(?:check\\s*-?in|checkin)\\s*(?:on\\s*)?(\\d{4}-\\d{2}-\\d{2})\\b",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern CHECK_OUT_PATTERN = Pattern.compile(
            "\\b(?:check\\s*-?out|checkout)\\s*(?:on\\s*)?(\\d{4}-\\d{2}-\\d{2})\\b",
            Pattern.CASE_INSENSITIVE);

    private static final Map<String, String> CITY_ALIASES = new LinkedHashMap<>();
    static {
        CITY_ALIASES.put("bangalore", "Bangalore");
        CITY_ALIASES.put("bengaluru", "Bangalore");
        CITY_ALIASES.put("mysore", "Mysore");
        CITY_ALIASES.put("mysuru", "Mysore");
        CITY_ALIASES.put("mumbai", "Mumbai");
        CITY_ALIASES.put("delhi", "Delhi");
        CITY_ALIASES.put("new delhi", "Delhi");
        CITY_ALIASES.put("noida", "Noida");
        CITY_ALIASES.put("gurgaon", "Gurgaon");
        CITY_ALIASES.put("gurugram", "Gurgaon");
        CITY_ALIASES.put("chennai", "Chennai");
        CITY_ALIASES.put("hyderabad", "Hyderabad");
        CITY_ALIASES.put("kolkata", "Kolkata");
        CITY_ALIASES.put("pune", "Pune");
        CITY_ALIASES.put("jaipur", "Jaipur");
        CITY_ALIASES.put("goa", "Goa");
        CITY_ALIASES.put("hampi", "Hampi");
        CITY_ALIASES.put("kochi", "Kochi");
        CITY_ALIASES.put("cochin", "Kochi");
        CITY_ALIASES.put("ahmedabad", "Ahmedabad");
        CITY_ALIASES.put("surat", "Surat");
        CITY_ALIASES.put("vadodara", "Vadodara");
        CITY_ALIASES.put("baroda", "Vadodara");
        CITY_ALIASES.put("lucknow", "Lucknow");
        CITY_ALIASES.put("indore", "Indore");
        CITY_ALIASES.put("bhopal", "Bhopal");
        CITY_ALIASES.put("nagpur", "Nagpur");
        CITY_ALIASES.put("visakhapatnam", "Visakhapatnam");
        CITY_ALIASES.put("vizag", "Visakhapatnam");
        CITY_ALIASES.put("coimbatore", "Coimbatore");
        CITY_ALIASES.put("madurai", "Madurai");
        CITY_ALIASES.put("trivandrum", "Thiruvananthapuram");
        CITY_ALIASES.put("thiruvananthapuram", "Thiruvananthapuram");
        CITY_ALIASES.put("agra", "Agra");
        CITY_ALIASES.put("amritsar", "Amritsar");
        CITY_ALIASES.put("varanasi", "Varanasi");
        CITY_ALIASES.put("banaras", "Varanasi");
    }

    public AiSearchParsedFilters parse(String query) {
        String normalizedQuery = query == null ? "" : query.trim();
        String lower = normalizedQuery.toLowerCase();

        AiSearchParsedFilters filters = new AiSearchParsedFilters();
        filters.setCity(extractCity(lower));
        filters.setRoomType(extractRoomType(lower));
        filters.setGuests(extractGuests(normalizedQuery));
        filters.setMaxPrice(extractMaxPrice(normalizedQuery));
        applyDates(normalizedQuery, filters);

        return filters;
    }

    private String extractCity(String lowerQuery) {
        for (Map.Entry<String, String> entry : CITY_ALIASES.entrySet()) {
            if (lowerQuery.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        return null;
    }

    private String extractRoomType(String lowerQuery) {
        if (lowerQuery.contains("family") || lowerQuery.contains("group")) {
            return "FAMILY";
        }
        if (lowerQuery.contains("single")) {
            return "SINGLE";
        }
        if (lowerQuery.contains("double") || lowerQuery.contains("twin") || lowerQuery.contains("couple")) {
            return "DOUBLE";
        }
        if (lowerQuery.contains("suite") || lowerQuery.contains("luxury")) {
            return "SUITE";
        }
        return null;
    }

    private Integer extractGuests(String query) {
        Matcher matcher = GUESTS_PATTERN.matcher(query);
        if (matcher.find()) {
            int value = Integer.parseInt(matcher.group(1));
            return (value >= 1 && value <= 20) ? value : null;
        }

        matcher = GUESTS_PREFIX_PATTERN.matcher(query);
        if (matcher.find()) {
            int value = Integer.parseInt(matcher.group(1));
            return (value >= 1 && value <= 20) ? value : null;
        }
        return null;
    }

    private BigDecimal extractMaxPrice(String query) {
        Matcher kMatcher = BUDGET_K_PATTERN.matcher(query);
        if (kMatcher.find()) {
            String raw = kMatcher.group(1);
            double value = Double.parseDouble(raw);
            return BigDecimal.valueOf(Math.round(value * 1000));
        }

        Matcher budgetMatcher = BUDGET_PATTERN.matcher(query);
        if (budgetMatcher.find()) {
            return new BigDecimal(budgetMatcher.group(1).replace(",", ""));
        }

        Matcher currencyMatcher = CURRENCY_AMOUNT_PATTERN.matcher(query);
        if (currencyMatcher.find()) {
            return new BigDecimal(currencyMatcher.group(1).replace(",", ""));
        }

        return null;
    }

    private void applyDates(String query, AiSearchParsedFilters filters) {
        Matcher rangeMatcher = DATE_RANGE_PATTERN.matcher(query);
        if (rangeMatcher.find()) {
            LocalDate start = parseIsoDate(rangeMatcher.group(1));
            LocalDate end = parseIsoDate(rangeMatcher.group(2));
            filters.setCheckIn(start);
            filters.setCheckOut(end);
            return;
        }

        LocalDate explicitCheckIn = null;
        LocalDate explicitCheckOut = null;

        Matcher checkInMatcher = CHECK_IN_PATTERN.matcher(query);
        if (checkInMatcher.find()) {
            explicitCheckIn = parseIsoDate(checkInMatcher.group(1));
        }

        Matcher checkOutMatcher = CHECK_OUT_PATTERN.matcher(query);
        if (checkOutMatcher.find()) {
            explicitCheckOut = parseIsoDate(checkOutMatcher.group(1));
        }

        if (explicitCheckIn != null || explicitCheckOut != null) {
            filters.setCheckIn(explicitCheckIn);
            filters.setCheckOut(explicitCheckOut);
            return;
        }

        Matcher dateMatcher = ISO_DATE_PATTERN.matcher(query);
        LocalDate first = null;
        LocalDate second = null;

        while (dateMatcher.find()) {
            String token = dateMatcher.group();
            LocalDate parsed = parseIsoDate(token);
            if (parsed == null) {
                continue;
            }

            if (first == null) {
                first = parsed;
            } else if (second == null) {
                second = parsed;
                break;
            }
        }

        filters.setCheckIn(first);
        filters.setCheckOut(second);
    }

    private LocalDate parseIsoDate(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(token);
        } catch (DateTimeParseException ignored) {
            return null;
        }
    }
}
