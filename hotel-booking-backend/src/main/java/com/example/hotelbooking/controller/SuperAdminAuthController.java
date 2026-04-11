package com.example.hotelbooking.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.hotelbooking.dto.auth.AuthResponse;
import com.example.hotelbooking.dto.auth.LoginRequest;
import com.example.hotelbooking.dto.auth.RegisterRequest;
import com.example.hotelbooking.service.SuperAdminAuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/super/auth")
public class SuperAdminAuthController {

    private final SuperAdminAuthService superAdminAuthService;

    public SuperAdminAuthController(SuperAdminAuthService superAdminAuthService) {
        this.superAdminAuthService = superAdminAuthService;
    }

    @GetMapping("/status")
    public SuperAdminStatusResponse status() {
        return new SuperAdminStatusResponse(superAdminAuthService.isSuperAdminRegistered());
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return superAdminAuthService.registerSuperAdmin(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return superAdminAuthService.loginSuperAdmin(request);
    }

    public record SuperAdminStatusResponse(boolean registered) {
    }
}

