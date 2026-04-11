package com.example.hotelbooking.ai.gateway;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.hotelbooking.dto.ai.AiSearchRequest;
import com.example.hotelbooking.dto.chat.ChatRequest;
import com.example.hotelbooking.dto.chat.ChatResponse;
import com.example.hotelbooking.dto.hotel.HotelSearchResultDto;
import com.example.hotelbooking.service.AiSearchService;
import com.example.hotelbooking.service.ChatService;

/**
 * Single entry point for all AI-related features. This keeps controllers
 * thin and makes it easier to extend with additional AI capabilities
 * (like admin analytics) later.
 */
@Service
public class AiGatewayService {

    private final AiSearchService aiSearchService;
    private final ChatService chatService;

    public AiGatewayService(AiSearchService aiSearchService, ChatService chatService) {
        this.aiSearchService = aiSearchService;
        this.chatService = chatService;
    }

    public List<HotelSearchResultDto> searchHotelsByNaturalLanguage(AiSearchRequest request) {
        return aiSearchService.searchWithAi(request.getQuery());
    }

    public ChatResponse chat(ChatRequest request, Long currentUserIdOrNull) {
        return chatService.handleChat(request, currentUserIdOrNull);
    }
}

