package com.example.hotelbooking.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.hotelbooking.dto.admin.AdminHotelRequest;
import com.example.hotelbooking.dto.admin.AdminHotelResponse;
import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.entity.HotelCategory;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.exception.ForbiddenException;
import com.example.hotelbooking.exception.UserNotFoundException;
import com.example.hotelbooking.repository.UserRepository;
import com.example.hotelbooking.service.AdminHotelService;

@RestController
@RequestMapping("/api/admin/hotels")
public class AdminHotelController {

    private final AdminHotelService adminHotelService;
    private final UserRepository userRepository;

    public AdminHotelController(AdminHotelService adminHotelService, UserRepository userRepository) {
        this.adminHotelService = adminHotelService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<AdminHotelResponse> getAdminHotels(Authentication authentication) {
        User admin = requireUser(authentication);
        return adminHotelService.listHotelsForAdmin(admin)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @PostMapping
    public AdminHotelResponse createHotel(@RequestBody AdminHotelRequest request, Authentication authentication) {
        User admin = requireUser(authentication);
        Hotel created = adminHotelService.createHotel(request, admin);
        return toResponse(created);
    }

    @PutMapping("/{hotelId}")
    public AdminHotelResponse updateHotel(@PathVariable Long hotelId,
            @RequestBody AdminHotelRequest request,
            Authentication authentication) {
        User admin = requireUser(authentication);
        Hotel updated = adminHotelService.updateHotel(hotelId, request, admin);
        return toResponse(updated);
    }

    private AdminHotelResponse toResponse(Hotel hotel) {
        List<String> categories = hotel.getCategories().stream().map(HotelCategory::name).toList();
        return new AdminHotelResponse(
                hotel.getId(),
                hotel.getName(),
                hotel.getCity(),
                hotel.getAddress(),
                hotel.getDescription(),
                hotel.getRating(),
                hotel.getBasePrice(),
                hotel.getImageUrl(),
                hotel.getAmenities(),
                hotel.isActive(),
                hotel.getAdmin() != null ? hotel.getAdmin().getId() : null,
                hotel.getAdmin() != null ? hotel.getAdmin().getName() : null,
                hotel.getAdmin() != null ? hotel.getAdmin().getEmail() : null,
                categories);
    }

    private User requireUser(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new ForbiddenException("Authentication is required");
        }

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new UserNotFoundException("User not found"));
    }
}
