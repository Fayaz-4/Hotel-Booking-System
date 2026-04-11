package com.example.hotelbooking.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.hotelbooking.dto.superadmin.SuperAdminDashboardStatsDto;
import com.example.hotelbooking.entity.Role;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.exception.ForbiddenException;
import com.example.hotelbooking.exception.UserNotFoundException;
import com.example.hotelbooking.repository.UserRepository;
import com.example.hotelbooking.service.SuperAdminDashboardService;

@RestController
@RequestMapping("/api/super")
public class SuperAdminDashboardController {

    private final SuperAdminDashboardService superAdminDashboardService;
    private final UserRepository userRepository;

    public SuperAdminDashboardController(
            SuperAdminDashboardService superAdminDashboardService,
            UserRepository userRepository) {
        this.superAdminDashboardService = superAdminDashboardService;
        this.userRepository = userRepository;
    }

    @GetMapping("/dashboard")
    public SuperAdminDashboardStatsDto getDashboard(Authentication authentication) {
        User superAdmin = requireUser(authentication);
        if (superAdmin.getRole() != Role.SUPER_ADMIN) {
            throw new ForbiddenException("Super admin access required");
        }
        return superAdminDashboardService.getDashboardStats();
    }

    private User requireUser(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new ForbiddenException("Authentication is required");
        }

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new UserNotFoundException("User not found"));
    }
}
