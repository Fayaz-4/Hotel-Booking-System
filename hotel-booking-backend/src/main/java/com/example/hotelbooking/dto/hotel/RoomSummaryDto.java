package com.example.hotelbooking.dto.hotel;

import java.math.BigDecimal;

import com.example.hotelbooking.entity.RoomType;

public class RoomSummaryDto {

    private Long id;
    private RoomType roomType;
    private Integer capacity;
    private BigDecimal pricePerNight;

    public RoomSummaryDto(Long id, RoomType roomType, Integer capacity, BigDecimal pricePerNight) {
        this.id = id;
        this.roomType = roomType;
        this.capacity = capacity;
        this.pricePerNight = pricePerNight;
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
}
