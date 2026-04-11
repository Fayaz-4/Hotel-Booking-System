 package com.example.hotelbooking.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "chat_messages")
public class ChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Chat message sender
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    // User message
    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    // AI reply
    @Column(nullable = false, columnDefinition = "TEXT")
    private String reply;

    // Optional booking context
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "context_booking_id")
    private Booking contextBooking;

    // Timestamp when message created
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getReply() {
        return reply;
    }

    public void setReply(String reply) {
        this.reply = reply;
    }

    public Booking getContextBooking() {
        return contextBooking;
    }

    public void setContextBooking(Booking contextBooking) {
        this.contextBooking = contextBooking;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}