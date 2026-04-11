package com.example.hotelbooking.dto.payment;

public class VerifyPaymentRequest {
    private Long bookingId;
    private String orderId;
    private String paymentId;
    private String signature;

    public VerifyPaymentRequest() {
    }

    public VerifyPaymentRequest(Long bookingId, String orderId, String paymentId, String signature) {
        this.bookingId = bookingId;
        this.orderId = orderId;
        this.paymentId = paymentId;
        this.signature = signature;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }
}
