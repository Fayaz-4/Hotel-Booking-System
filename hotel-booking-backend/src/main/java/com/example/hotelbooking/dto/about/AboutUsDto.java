package com.example.hotelbooking.dto.about;

import java.time.LocalDateTime;

public class AboutUsDto {
    private String headline;
    private String body;
    private LocalDateTime updatedAt;

    public AboutUsDto(String headline, String body, LocalDateTime updatedAt) {
        this.headline = headline;
        this.body = body;
        this.updatedAt = updatedAt;
    }

    public String getHeadline() {
        return headline;
    }

    public void setHeadline(String headline) {
        this.headline = headline;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}

