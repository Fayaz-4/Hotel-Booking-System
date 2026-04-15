package com.example.hotelbooking.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;

import com.example.hotelbooking.dto.admin.AdminHotelRequest;
import com.example.hotelbooking.dto.admin.AdminHotelResponse;
import com.example.hotelbooking.dto.admin.AdminImageUploadResponse;
import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.entity.HotelCategory;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.exception.ForbiddenException;
import com.example.hotelbooking.exception.UserNotFoundException;
import com.example.hotelbooking.repository.UserRepository;
import com.example.hotelbooking.service.AdminHotelService;

import java.util.List;

@RestController
@RequestMapping("/api/admin/hotel")
public class AdminSelfHotelController {

    private final AdminHotelService adminHotelService;
    private final UserRepository userRepository;

    public AdminSelfHotelController(AdminHotelService adminHotelService, UserRepository userRepository) {
        this.adminHotelService = adminHotelService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public AdminHotelResponse getAdminHotel(Authentication authentication) {
        User admin = requireUser(authentication);
        Hotel hotel = adminHotelService.getHotelForAdmin(admin);
        return toResponse(hotel);
    }

    @PutMapping
    public AdminHotelResponse updateAdminHotel(@RequestBody AdminHotelRequest request, Authentication authentication) {
        User admin = requireUser(authentication);
        Hotel updated = adminHotelService.updateHotelForAdmin(request, admin);
        return toResponse(updated);
    }

    @PostMapping(value = "/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AdminImageUploadResponse uploadHotelImage(@RequestParam("file") MultipartFile file,
            Authentication authentication) {
        User admin = requireUser(authentication);
        Hotel updated = adminHotelService.updateHotelImage(file, admin);
        return new AdminImageUploadResponse(updated.getImageUrl());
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
