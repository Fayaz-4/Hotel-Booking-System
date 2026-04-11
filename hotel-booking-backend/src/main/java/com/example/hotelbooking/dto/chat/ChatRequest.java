 package com.example.hotelbooking.dto.chat;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

/**
 * Request DTO used for chatbot interactions.
 * 
 * Contains the user message and optional context
 * such as booking ID or search filters.
 */
public class ChatRequest {

    @NotBlank(message = "message must not be blank")
    private String message;

    // Optional booking reference for booking-related queries
    private Long bookingId;

    // Optional fields for AI hotel search
    private String city;

    private LocalDate checkInDate;

    private LocalDate checkOutDate;

    private Integer guests;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public void setCheckInDate(LocalDate checkInDate) {
        this.checkInDate = checkInDate;
    }

    public LocalDate getCheckOutDate() {
        return checkOutDate;
    }

    public void setCheckOutDate(LocalDate checkOutDate) {
        this.checkOutDate = checkOutDate;
    }

    public Integer getGuests() {
        return guests;
    }

    public void setGuests(Integer guests) {
        this.guests = guests;
    }
}