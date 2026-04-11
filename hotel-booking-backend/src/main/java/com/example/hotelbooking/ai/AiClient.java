package com.example.hotelbooking.ai;

import com.example.hotelbooking.dto.ai.AiSearchParsedFilters;

public interface AiClient {
    AiSearchParsedFilters parseSearchQuery(String userQuery) throws AiClientException;
}
