package com.example.hotelbooking.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.hotelbooking.dto.admin.AdminHotelRequest;
import com.example.hotelbooking.dto.admin.AdminHotelResponse;
import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.entity.HotelCategory;
import com.example.hotelbooking.entity.Role;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.exception.ForbiddenException;
import com.example.hotelbooking.exception.UserNotFoundException;
import com.example.hotelbooking.repository.UserRepository;
import com.example.hotelbooking.service.SuperAdminHotelService;

import java.util.List;

@RestController
@RequestMapping("/api/super/hotels")
public class SuperAdminHotelController {

    private final SuperAdminHotelService superAdminHotelService;
    private final UserRepository userRepository;

    public SuperAdminHotelController(SuperAdminHotelService superAdminHotelService, UserRepository userRepository) {
        this.superAdminHotelService = superAdminHotelService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<AdminHotelResponse> listHotels(
            @RequestParam(value = "includeInactive", defaultValue = "false") boolean includeInactive,
            Authentication authentication) {
        requireSuperAdmin(authentication);
        return superAdminHotelService.listAllHotels(includeInactive)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdminHotelResponse createHotel(@RequestBody AdminHotelRequest request, Authentication authentication) {
        requireSuperAdmin(authentication);
        Hotel created = superAdminHotelService.createHotel(request);
        return toResponse(created);
    }

    @PutMapping("/{hotelId}")
    public AdminHotelResponse updateHotel(
            @PathVariable Long hotelId,
            @RequestBody AdminHotelRequest request,
            Authentication authentication) {
        requireSuperAdmin(authentication);
        Hotel updated = superAdminHotelService.updateHotel(hotelId, request);
        return toResponse(updated);
    }

    @DeleteMapping("/{hotelId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteHotel(@PathVariable Long hotelId, Authentication authentication) {
        requireSuperAdmin(authentication);
        superAdminHotelService.deleteHotel(hotelId);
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

    private User requireSuperAdmin(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new ForbiddenException("Authentication is required");
        }

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        if (user.getRole() != Role.SUPER_ADMIN) {
            throw new ForbiddenException("Super admin access required");
        }

        return user;
    }
}
