package com.example.hotelbooking.dto.hotel;

import java.math.BigDecimal;
import java.util.List;

public class HotelSearchResultDto {

    private Long id;
    private String name;
    private String city;
    private String address;
    private BigDecimal rating;
    private String imageUrl;
    private List<RoomSummaryDto> rooms;
    private List<String> categories;

    public HotelSearchResultDto(Long id, String name, String city, String address, BigDecimal rating, String imageUrl, List<RoomSummaryDto> rooms, List<String> categories) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.address = address;
        this.rating = rating;
        this.imageUrl = imageUrl;
        this.rooms = rooms;
        this.categories = categories;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public BigDecimal getRating() {
        return rating;
    }

    public void setRating(BigDecimal rating) {
        this.rating = rating;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public List<RoomSummaryDto> getRooms() {
        return rooms;
    }

    public void setRooms(List<RoomSummaryDto> rooms) {
        this.rooms = rooms;
    }

    public List<String> getCategories() {
        return categories;
    }

    public void setCategories(List<String> categories) {
        this.categories = categories;
    }
}
