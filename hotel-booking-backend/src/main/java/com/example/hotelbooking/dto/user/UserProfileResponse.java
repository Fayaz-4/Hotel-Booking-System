package com.example.hotelbooking.dto.user;

import com.example.hotelbooking.entity.Role;
import com.example.hotelbooking.entity.AdminApprovalStatus;

public record UserProfileResponse(
        String name,
        String email,
        String phone,
        Role role,
        AdminApprovalStatus adminApprovalStatus) {
}
