package com.example.hotelbooking.dto.hotel;

import java.util.List;

public class CategorySectionDto {
    private String categoryKey;
    private String label;
    private String description;
    private List<HotelSearchResultDto> hotels;

    public CategorySectionDto(String categoryKey, String label, String description, List<HotelSearchResultDto> hotels) {
        this.categoryKey = categoryKey;
        this.label = label;
        this.description = description;
        this.hotels = hotels;
    }

    // Getters and Setters
    public String getCategoryKey() {
        return categoryKey;
    }

    public void setCategoryKey(String categoryKey) {
        this.categoryKey = categoryKey;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<HotelSearchResultDto> getHotels() {
        return hotels;
    }

    public void setHotels(List<HotelSearchResultDto> hotels) {
        this.hotels = hotels;
    }
}
