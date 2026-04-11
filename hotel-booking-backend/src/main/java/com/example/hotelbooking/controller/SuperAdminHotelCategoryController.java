package com.example.hotelbooking.controller;

import java.util.Arrays;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.hotelbooking.dto.admin.AdminHotelResponse;
import com.example.hotelbooking.dto.hotel.HotelCategoryOptionDto;
import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.entity.HotelCategory;
import com.example.hotelbooking.service.SuperAdminHotelService;

@RestController
@RequestMapping("/api/super/hotel-categories")
public class SuperAdminHotelCategoryController {

    private final SuperAdminHotelService superAdminHotelService;

    public SuperAdminHotelCategoryController(SuperAdminHotelService superAdminHotelService) {
        this.superAdminHotelService = superAdminHotelService;
    }

    @GetMapping
    public List<HotelCategoryOptionDto> listCategories() {
        return Arrays.stream(HotelCategory.values())
                .map(category -> new HotelCategoryOptionDto(category.name(), formatCategoryLabel(category)))
                .toList();
    }

    @PostMapping("/{categoryKey}/hotels/{hotelId}")
    @ResponseStatus(HttpStatus.OK)
    public AdminHotelResponse addHotelToCategory(@PathVariable String categoryKey, @PathVariable Long hotelId) {
        HotelCategory category = parseCategory(categoryKey);
        Hotel updated = superAdminHotelService.addHotelToCategory(hotelId, category);
        return superAdminHotelService.toAdminHotelResponse(updated);
    }

    @DeleteMapping("/{categoryKey}/hotels/{hotelId}")
    @ResponseStatus(HttpStatus.OK)
    public AdminHotelResponse removeHotelFromCategory(@PathVariable String categoryKey, @PathVariable Long hotelId) {
        HotelCategory category = parseCategory(categoryKey);
        Hotel updated = superAdminHotelService.removeHotelFromCategory(hotelId, category);
        return superAdminHotelService.toAdminHotelResponse(updated);
    }

    private HotelCategory parseCategory(String categoryKey) {
        if (categoryKey == null || categoryKey.isBlank()) {
            throw new IllegalArgumentException("Category is required");
        }
        try {
            return HotelCategory.valueOf(categoryKey.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Unknown category: " + categoryKey);
        }
    }

    private String formatCategoryLabel(HotelCategory category) {
        return Arrays.stream(category.name().split("_"))
                .filter(word -> !word.isBlank())
                .map(word -> word.substring(0, 1).toUpperCase() + word.substring(1).toLowerCase())
                .reduce((a, b) -> a + " " + b)
                .orElse(category.name());
    }
}

