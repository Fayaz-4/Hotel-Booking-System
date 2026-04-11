package com.example.hotelbooking.dto.admin;

import com.example.hotelbooking.entity.RoomType;
import java.math.BigDecimal;
import java.util.List;

public record AdminRoomResponse(
    Long id,
    Long hotelId,
    RoomType roomType,
    Integer capacity,
    BigDecimal pricePerNight,
    String roomNumber,
    String amenities,
    List<String> imageUrls,
    boolean isActive
) {}
