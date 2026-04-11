package com.example.hotelbooking.controller;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.hotelbooking.ai.gateway.AiGatewayService;
import com.example.hotelbooking.dto.chat.ChatRequest;
import com.example.hotelbooking.dto.chat.ChatResponse;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.repository.UserRepository;
import com.example.hotelbooking.service.RateLimiterService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final AiGatewayService aiGatewayService;
    private final RateLimiterService rateLimiterService;
    private final UserRepository userRepository;

    public ChatController(
            AiGatewayService aiGatewayService,
            RateLimiterService rateLimiterService,
            UserRepository userRepository) {
        this.aiGatewayService = aiGatewayService;
        this.rateLimiterService = rateLimiterService;
        this.userRepository = userRepository;
    }

    @PostMapping
    public ChatResponse chat(
            @Valid @RequestBody ChatRequest request,
            Authentication authentication,
            HttpServletRequest httpRequest) {
        Long currentUserIdOrNull = extractOptionalUserId(authentication);
        String identifier = currentUserIdOrNull != null
                ? "user:" + currentUserIdOrNull
                : "ip:" + (httpRequest.getRemoteAddr() != null ? httpRequest.getRemoteAddr() : "unknown");
        rateLimiterService.assertWithinLimit("chat-ai", identifier);
        return aiGatewayService.chat(request, currentUserIdOrNull);
    }

    private Long extractOptionalUserId(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return null;
        }

        Object principal = authentication.getPrincipal();
        if (!(principal instanceof UserDetails userDetails)) {
            return null;
        }

        User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
        return user != null ? user.getId() : null;
    }
}
