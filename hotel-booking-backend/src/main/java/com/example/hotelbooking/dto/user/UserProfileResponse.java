package com.example.hotelbooking.dto.user;

import com.example.hotelbooking.entity.Role;

public record UserProfileResponse(
        String name,
        String email,
        String phone,
        Role role) {
}
