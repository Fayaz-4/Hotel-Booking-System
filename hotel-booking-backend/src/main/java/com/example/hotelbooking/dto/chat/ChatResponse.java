 package com.example.hotelbooking.dto.chat;

import java.time.LocalDateTime;

/**
 * Response DTO returned by the chatbot API.
 * Contains the AI reply and metadata about the response.
 */
public class ChatResponse {

    private String reply;

    private String status;

    private String actionPerformed;

    private LocalDateTime timestamp;

    public ChatResponse() {
        this.timestamp = LocalDateTime.now();
        this.status = "SUCCESS";
    }

    public ChatResponse(String reply) {
        this.reply = reply;
        this.timestamp = LocalDateTime.now();
        this.status = "SUCCESS";
    }

    public String getReply() {
        return reply;
    }

    public void setReply(String reply) {
        this.reply = reply;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getActionPerformed() {
        return actionPerformed;
    }

    public void setActionPerformed(String actionPerformed) {
        this.actionPerformed = actionPerformed;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}