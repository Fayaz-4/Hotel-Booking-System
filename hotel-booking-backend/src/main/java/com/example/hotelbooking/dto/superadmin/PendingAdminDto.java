package com.example.hotelbooking.dto.superadmin;

public record PendingAdminDto(
        Long id,
        String name,
        String email,
        String hotelName,
        String city,
        String status) {
}
