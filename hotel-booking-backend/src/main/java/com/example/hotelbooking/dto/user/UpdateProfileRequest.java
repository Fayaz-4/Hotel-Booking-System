package com.example.hotelbooking.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @NotBlank(message = "Name is required")
        String name,
        @Size(max = 20, message = "Phone cannot exceed 20 characters")
        String phone) {
}
