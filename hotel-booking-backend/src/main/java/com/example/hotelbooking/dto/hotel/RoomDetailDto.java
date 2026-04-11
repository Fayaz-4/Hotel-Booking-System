package com.example.hotelbooking.dto.hotel;

import java.math.BigDecimal;
import java.util.List;

import com.example.hotelbooking.entity.RoomType;

public class RoomDetailDto {

    private Long id;
    private RoomType roomType;
    private Integer capacity;
    private BigDecimal pricePerNight;
    private String amenities;
    private List<String> imageUrls;

    public RoomDetailDto(Long id, RoomType roomType, Integer capacity, BigDecimal pricePerNight, String amenities, List<String> imageUrls) {
        this.id = id;
        this.roomType = roomType;
        this.capacity = capacity;
        this.pricePerNight = pricePerNight;
        this.amenities = amenities;
        this.imageUrls = imageUrls;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public RoomType getRoomType() {
        return roomType;
    }

    public void setRoomType(RoomType roomType) {
        this.roomType = roomType;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public BigDecimal getPricePerNight() {
        return pricePerNight;
    }

    public void setPricePerNight(BigDecimal pricePerNight) {
        this.pricePerNight = pricePerNight;
    }

    public String getAmenities() {
        return amenities;
    }

    public void setAmenities(String amenities) {
        this.amenities = amenities;
    }

    public List<String> getImageUrls() {
        return imageUrls;
    }

    public void setImageUrls(List<String> imageUrls) {
        this.imageUrls = imageUrls;
    }
}
