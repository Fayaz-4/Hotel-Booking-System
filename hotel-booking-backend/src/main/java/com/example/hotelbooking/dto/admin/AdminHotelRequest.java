package com.example.hotelbooking.dto.admin;

import java.math.BigDecimal;

public record AdminHotelRequest(
        String name,
        String city,
        String address,
        String description,
        BigDecimal rating,
        BigDecimal basePrice,
        String imageUrl,
        String amenities,
        Boolean isActive) {
}
