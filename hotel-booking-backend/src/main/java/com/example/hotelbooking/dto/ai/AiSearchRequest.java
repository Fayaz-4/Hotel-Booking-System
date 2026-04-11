package com.example.hotelbooking.dto.ai;

import jakarta.validation.constraints.NotBlank;

public class AiSearchRequest {
    @NotBlank(message = "query must not be blank")
    private String query;

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }
}
