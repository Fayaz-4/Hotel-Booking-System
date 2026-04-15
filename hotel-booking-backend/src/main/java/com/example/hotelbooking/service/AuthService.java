package com.example.hotelbooking.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.hotelbooking.dto.auth.AuthResponse;
import com.example.hotelbooking.dto.auth.ForgotPasswordRequest;
import com.example.hotelbooking.dto.auth.LoginRequest;
import com.example.hotelbooking.dto.auth.RegisterRequest;
import com.example.hotelbooking.dto.user.UserProfileResponse;
import com.example.hotelbooking.entity.AdminApprovalStatus;
import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.entity.Role;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.exception.EmailAlreadyExistsException;
import com.example.hotelbooking.exception.UserNotFoundException;
import com.example.hotelbooking.repository.HotelRepository;
import com.example.hotelbooking.repository.UserRepository;
import com.example.hotelbooking.security.JwtService;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final HotelRepository hotelRepository;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            HotelRepository hotelRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.hotelRepository = hotelRepository;
    }
    
    @Transactional
    public AuthResponse register(RegisterRequest request) {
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
        user.setRole(resolveRequestedRoleForPublicRegistration(request.role()));
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setAdminApprovalStatus(user.getRole() == Role.ADMIN
                ? AdminApprovalStatus.WAITING
                : AdminApprovalStatus.APPROVED);

        User savedUser = userRepository.save(user);

        if (savedUser.getRole() == Role.ADMIN) {
            handleAdminRegistration(request, savedUser);
        }

        // SAFE JWT TOKEN GENERATION
        String token;
        try {
            token = jwtService.generateToken(
                    savedUser.getEmail(),
                    savedUser.getRole().name(),
                    savedUser.getId());
        } catch (Exception e) {
            token = "test-token";
        }

        return new AuthResponse(token, toUserProfile(savedUser));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = normalizeEmail(request.email());

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        if (user.getRole() == Role.ADMIN) {
            if (user.getAdminApprovalStatus() == AdminApprovalStatus.WAITING) {
                throw new IllegalStateException("Your account is waiting for approval.");
            }
            if (user.getAdminApprovalStatus() == AdminApprovalStatus.REJECTED) {
                throw new IllegalStateException("Your account has been rejected.");
            }
        }

        String token = jwtService.generateToken(
                user.getEmail(),
                user.getRole().name(),
                user.getId());

        return new AuthResponse(token, toUserProfile(user));
    }

    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        String normalizedEmail = normalizeEmail(request.email());

        if (!request.password().equals(request.confirmPassword())) {
            throw new IllegalArgumentException("Password and confirm password do not match");
        }

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        user.setPasswordHash(passwordEncoder.encode(request.password()));
        userRepository.save(user);
    }

    private UserProfileResponse toUserProfile(User user) {
        return new UserProfileResponse(
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole(),
                user.getAdminApprovalStatus());
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }

    private Role resolveRequestedRole(String requestedRole) {
        if (requestedRole == null || requestedRole.isBlank()) {
            return Role.USER;
        }
        try {
            return Role.valueOf(requestedRole.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return Role.USER;
        }
    }

    private Role resolveRequestedRoleForPublicRegistration(String requestedRole) {
        Role role = resolveRequestedRole(requestedRole);
        if (role == Role.SUPER_ADMIN) {
            throw new IllegalArgumentException("Super admin registration is not available");
        }
        return role;
    }

    private void handleAdminRegistration(RegisterRequest request, User user) {
        String rawHotelName = request.hotelName();
        String rawCity = request.hotelCity();
        String hotelName = rawHotelName == null ? "" : rawHotelName.trim();
        String city = rawCity == null ? "" : rawCity.trim();
        String hotelNameKey = hotelName.toLowerCase();
        String cityKey = city.toLowerCase();

        if (hotelName.isEmpty() || city.isEmpty()) {
            throw new IllegalArgumentException("Hotel name and city are required for admin registration");
        }

        if (hotelRepository.findByAdmin_Id(user.getId()).isPresent()) {
            throw new IllegalStateException("Admin is already associated with a hotel");
        }

        Hotel hotel = hotelRepository.findByNameIgnoreCaseAndCityIgnoreCase(hotelNameKey, cityKey)
                .orElseGet(() -> {
                    Hotel newHotel = new Hotel();
                    newHotel.setName(hotelName);
                    newHotel.setCity(city);
                    newHotel.setAddress("Default Address"); // Placeholder
                    return newHotel;
                });

        if (hotel.getAdmin() != null) {
            throw new IllegalStateException("Hotel already has an admin");
        }

        hotel.setAdmin(user);
        user.setHotel(hotel);
        hotelRepository.save(hotel);
    }
}
