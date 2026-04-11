package com.example.hotelbooking.dto.hotel;

import java.math.BigDecimal;
import java.util.List;

public class HotelDetailsDto {

    private Long id;
    private String name;
    private String city;
    private String address;
    private String imageUrl;
    private String description;
    private BigDecimal rating;
    private List<String> categories;
    private List<RoomDetailDto> rooms;

    public HotelDetailsDto(Long id, String name, String city, String address, String imageUrl, String description, BigDecimal rating, List<String> categories, List<RoomDetailDto> rooms) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.address = address;
        this.imageUrl = imageUrl;
        this.description = description;
        this.rating = rating;
        this.categories = categories;
        this.rooms = rooms;
    }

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

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getRating() {
        return rating;
    }

    public void setRating(BigDecimal rating) {
        this.rating = rating;
    }

    public List<RoomDetailDto> getRooms() {
        return rooms;
    }

    public void setRooms(List<RoomDetailDto> rooms) {
        this.rooms = rooms;
    }

    public List<String> getCategories() {
        return categories;
    }

    public void setCategories(List<String> categories) {
        this.categories = categories;
    }
}
