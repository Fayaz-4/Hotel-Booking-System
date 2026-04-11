package com.example.hotelbooking.dto.auth;

import com.example.hotelbooking.dto.user.UserProfileResponse;

public record AuthResponse(
        String token,
        UserProfileResponse user) {
}
