package com.example.hotelbooking.dto.payment;

import com.example.hotelbooking.entity.BookingStatus;
import com.example.hotelbooking.entity.PaymentStatus;
public class PaymentStatusResponse {
    private Long bookingId;
    private PaymentStatus paymentStatus;
    private BookingStatus bookingStatus;
    private String message;

    public PaymentStatusResponse() {
    }

    public PaymentStatusResponse(Long bookingId, PaymentStatus paymentStatus, BookingStatus bookingStatus,
            String message) {
        this.bookingId = bookingId;
        this.paymentStatus = paymentStatus;
        this.bookingStatus = bookingStatus;
        this.message = message;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public BookingStatus getBookingStatus() {
        return bookingStatus;
    }

    public void setBookingStatus(BookingStatus bookingStatus) {
        this.bookingStatus = bookingStatus;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
