package com.example.hotelbooking.dto.payment;

public class CreateOrderResponse {
    private String keyId;
    private String orderId;
    private Long amount;
    private String currency;
    private Long bookingId;

    public CreateOrderResponse() {
    }

    public CreateOrderResponse(String keyId, String orderId, Long amount, String currency, Long bookingId) {
        this.keyId = keyId;
        this.orderId = orderId;
        this.amount = amount;
        this.currency = currency;
        this.bookingId = bookingId;
    }

    public String getKeyId() {
        return keyId;
    }

    public void setKeyId(String keyId) {
        this.keyId = keyId;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public Long getAmount() {
        return amount;
    }

    public void setAmount(Long amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }
}
