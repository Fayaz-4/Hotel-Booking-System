package com.example.hotelbooking.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.hotelbooking.dto.admin.AdminBookingSummaryDto;
import com.example.hotelbooking.entity.Role;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.exception.ForbiddenException;
import com.example.hotelbooking.exception.UserNotFoundException;
import com.example.hotelbooking.repository.UserRepository;
import com.example.hotelbooking.service.AdminBookingService;

@RestController
@RequestMapping("/api/admin")
public class AdminBookingController {

    private final AdminBookingService adminBookingService;
    private final UserRepository userRepository;

    public AdminBookingController(AdminBookingService adminBookingService, UserRepository userRepository) {
        this.adminBookingService = adminBookingService;
        this.userRepository = userRepository;
    }

    @GetMapping("/bookings")
    public List<AdminBookingSummaryDto> getBookings(Authentication authentication) {
        User admin = requireUser(authentication);
        if (admin.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Admin access required");
        }
        return adminBookingService.getBookingsForAdmin(admin);
    }

    private User requireUser(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new ForbiddenException("Authentication is required");
        }

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new UserNotFoundException("User not found"));
    }
}
