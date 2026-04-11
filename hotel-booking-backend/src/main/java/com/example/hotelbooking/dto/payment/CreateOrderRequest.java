package com.example.hotelbooking.dto.payment;

public class CreateOrderRequest {
    private Long bookingId;

    public CreateOrderRequest() {
    }

    public CreateOrderRequest(Long bookingId) {
        this.bookingId = bookingId;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }
}
