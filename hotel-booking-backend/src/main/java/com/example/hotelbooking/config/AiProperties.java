package com.example.hotelbooking.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ai")
public class AiProperties {

    private String provider;
    private String apiKey;
    private String apiUrl;

    /**
     * Optional timeout in milliseconds for AI HTTP calls.
     * Defaults are applied in {@link com.example.hotelbooking.config.WebClientConfig}
     * when this value is null or zero.
     */
    private Integer timeoutMs;

    /**
     * Optional tuning knobs for different use cases.
     * These are intentionally simple and can be extended later
     * without breaking configuration.
     */
    private Integer maxTokensSearch;
    private Integer maxTokensChat;
    private Double temperatureSearch;
    private Double temperatureChat;
    private Integer rateLimitPerUserPerMinute;

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getApiUrl() {
        return apiUrl;
    }

    public void setApiUrl(String apiUrl) {
        this.apiUrl = apiUrl;
    }

    public Integer getTimeoutMs() {
        return timeoutMs;
    }

    public void setTimeoutMs(Integer timeoutMs) {
        this.timeoutMs = timeoutMs;
    }

    public Integer getMaxTokensSearch() {
        return maxTokensSearch;
    }

    public void setMaxTokensSearch(Integer maxTokensSearch) {
        this.maxTokensSearch = maxTokensSearch;
    }

    public Integer getMaxTokensChat() {
        return maxTokensChat;
    }

    public void setMaxTokensChat(Integer maxTokensChat) {
        this.maxTokensChat = maxTokensChat;
    }

    public Double getTemperatureSearch() {
        return temperatureSearch;
    }

    public void setTemperatureSearch(Double temperatureSearch) {
        this.temperatureSearch = temperatureSearch;
    }

    public Double getTemperatureChat() {
        return temperatureChat;
    }

    public void setTemperatureChat(Double temperatureChat) {
        this.temperatureChat = temperatureChat;
    }

    public Integer getRateLimitPerUserPerMinute() {
        return rateLimitPerUserPerMinute;
    }

    public void setRateLimitPerUserPerMinute(Integer rateLimitPerUserPerMinute) {
        this.rateLimitPerUserPerMinute = rateLimitPerUserPerMinute;
    }
}
