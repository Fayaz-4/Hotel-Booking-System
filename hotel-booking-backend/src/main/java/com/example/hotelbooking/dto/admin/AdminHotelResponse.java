package com.example.hotelbooking.dto.admin;

import java.math.BigDecimal;
import java.util.List;

public record AdminHotelResponse(
        Long id,
        String name,
        String city,
        String address,
        String description,
        BigDecimal rating,
        BigDecimal basePrice,
        String imageUrl,
        String amenities,
        boolean isActive,
        Long adminUserId,
        List<String> categories) {
}
