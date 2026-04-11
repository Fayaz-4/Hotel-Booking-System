package com.example.hotelbooking.controller;

import java.util.List;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.example.hotelbooking.ai.gateway.AiGatewayService;
import com.example.hotelbooking.dto.ai.AiSearchRequest;
import com.example.hotelbooking.dto.hotel.HotelSearchResultDto;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.repository.UserRepository;
import com.example.hotelbooking.service.RateLimiterService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/search")
public class AiSearchController {

    private final AiGatewayService aiGatewayService;
    private final RateLimiterService rateLimiterService;
    private final UserRepository userRepository;

    public AiSearchController(
            AiGatewayService aiGatewayService,
            RateLimiterService rateLimiterService,
            UserRepository userRepository) {
        this.aiGatewayService = aiGatewayService;
        this.rateLimiterService = rateLimiterService;
        this.userRepository = userRepository;
    }

    @PostMapping("/ai")
    public List<HotelSearchResultDto> searchWithAi(
            @Valid @RequestBody AiSearchRequest request,
            Authentication authentication,
            HttpServletRequest httpRequest) {

        String identifier = resolveRateLimitIdentifier(authentication, httpRequest);
        rateLimiterService.assertWithinLimit("search-ai", identifier);

        return aiGatewayService.searchHotelsByNaturalLanguage(request);
    }

    private String resolveRateLimitIdentifier(Authentication authentication, HttpServletRequest request) {
        if (authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            Object principal = authentication.getPrincipal();
            if (principal instanceof UserDetails userDetails) {
                User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
                if (user != null) {
                    return "user:" + user.getId();
                }
            }
        }
        String ip = request.getRemoteAddr();
        return "ip:" + (ip != null ? ip : "unknown");
    }
}
