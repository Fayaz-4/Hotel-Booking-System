package com.example.hotelbooking.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.hotelbooking.dto.auth.AuthResponse;
import com.example.hotelbooking.dto.auth.LoginRequest;
import com.example.hotelbooking.dto.auth.RegisterRequest;
import com.example.hotelbooking.dto.user.UserProfileResponse;
import com.example.hotelbooking.entity.Role;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.exception.EmailAlreadyExistsException;
import com.example.hotelbooking.exception.ForbiddenException;
import com.example.hotelbooking.exception.UserNotFoundException;
import com.example.hotelbooking.repository.UserRepository;
import com.example.hotelbooking.security.JwtService;

@Service
public class SuperAdminAuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public SuperAdminAuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse registerSuperAdmin(RegisterRequest request) {
        if (userRepository.existsByRole(Role.SUPER_ADMIN)) {
            throw new IllegalStateException("Super admin is already registered");
        }

        String normalizedEmail = normalizeEmail(request.email());

        if (!request.password().equals(request.confirmPassword())) {
            throw new IllegalArgumentException("Password and confirm password do not match");
        }

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new EmailAlreadyExistsException("Email already exists");
        }

        User user = new User();
        user.setName(request.fullName());
        user.setEmail(normalizedEmail);
        user.setPhone(request.phoneNumber() == null ? "" : request.phoneNumber());
        user.setRole(Role.SUPER_ADMIN);
        user.setPasswordHash(passwordEncoder.encode(request.password()));

        User saved = userRepository.save(user);

        String token = jwtService.generateToken(
                saved.getEmail(),
                saved.getRole().name(),
                saved.getId());

        return new AuthResponse(token, toUserProfile(saved));
    }

    @Transactional(readOnly = true)
    public AuthResponse loginSuperAdmin(LoginRequest request) {
        String normalizedEmail = normalizeEmail(request.email());

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.password()));

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        if (user.getRole() != Role.SUPER_ADMIN) {
            throw new ForbiddenException("Super admin access required");
        }

        String token = jwtService.generateToken(
                user.getEmail(),
                user.getRole().name(),
                user.getId());

        return new AuthResponse(token, toUserProfile(user));
    }

    @Transactional(readOnly = true)
    public boolean isSuperAdminRegistered() {
        return userRepository.existsByRole(Role.SUPER_ADMIN);
    }

    private UserProfileResponse toUserProfile(User user) {
        return new UserProfileResponse(
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole());
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }
}

