package com.example.hotelbooking.dto.admin;

import com.example.hotelbooking.entity.RoomType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

public record AdminRoomRequest(
    @NotNull(message = "Room type is required")
    RoomType roomType,

    @NotNull(message = "Capacity is required")
    @Min(value = 1, message = "Capacity must be at least 1")
    Integer capacity,

    @NotNull(message = "Price per night is required")
    @Min(value = 0, message = "Price must be non-negative")
    BigDecimal pricePerNight,

    String roomNumber,
    String amenities,
    List<String> imageUrls,
    Boolean isActive
) {}
