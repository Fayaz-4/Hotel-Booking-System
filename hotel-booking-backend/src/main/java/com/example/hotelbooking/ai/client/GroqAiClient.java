package com.example.hotelbooking.ai.client;

import java.time.Duration;
import java.util.List;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.example.hotelbooking.ai.AiClientException;
import com.example.hotelbooking.config.AiProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import reactor.core.publisher.Mono;

/**
 * Low-level client for calling the Groq OpenAI-compatible Chat Completions API.
 *
 * This class is intentionally generic so that both search and chatbot
 * services can reuse it with different prompts and options.
 */
@Component
public class GroqAiClient {

    private static final Logger log = LoggerFactory.getLogger(GroqAiClient.class);

    private static final String DEFAULT_MODEL = "llama-3.1-8b-instant";

    private final WebClient aiWebClient;
    private final AiProperties aiProperties;
    private final ObjectMapper objectMapper;

    public GroqAiClient(WebClient aiWebClient, AiProperties aiProperties, ObjectMapper objectMapper) {
        this.aiWebClient = aiWebClient;
        this.aiProperties = aiProperties;
        this.objectMapper = objectMapper;
    }

    /**
     * Represents a single message in the chat completion API.
     */
    public record Message(String role, String content) {
        public Message {
            Objects.requireNonNull(role, "role must not be null");
            Objects.requireNonNull(content, "content must not be null");
        }
    }

    /**
     * Options for a Groq completion request.
     */
    public record GroqOptions(
            String model,
            Double temperature,
            Integer maxTokens,
            Duration timeoutOverride) {
    }

    /**
     * Sends a chat completion request to Groq and returns the assistant text.
     */
    @SuppressWarnings("null")
    public String complete(List<Message> messages, GroqOptions options) throws AiClientException {

        if (messages == null || messages.isEmpty()) {
            throw new AiClientException("At least one message is required for Groq completion");
        }

        try {
            ObjectNode root = objectMapper.createObjectNode();
            root.put("model", options != null && options.model != null ? options.model : DEFAULT_MODEL);

            ArrayNode msgArray = root.putArray("messages");
            for (Message m : messages) {
                ObjectNode msg = msgArray.addObject();
                msg.put("role", m.role());
                msg.put("content", m.content());
            }

            if (options != null) {
                if (options.temperature != null) {
                    root.put("temperature", options.temperature);
                }
                if (options.maxTokens != null) {
                    root.put("max_tokens", options.maxTokens);
                }
            }

            String apiUrl = Objects.requireNonNull(aiProperties.getApiUrl(), "AI API URL is required");
            String apiKey = aiProperties.getApiKey();
            if (apiKey == null || apiKey.isBlank()) {
                throw new AiClientException("AI API key is not configured");
            }

            WebClient.RequestHeadersSpec<?> requestSpec = aiWebClient.post()
                    .uri(apiUrl)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(root);

            Mono<JsonNode> responseMono = requestSpec.retrieve()
                    .bodyToMono(JsonNode.class);

            JsonNode response;
            if (options != null && options.timeoutOverride != null) {
                response = responseMono.block(options.timeoutOverride);
            } else {
                response = responseMono.block();
            }

            if (response == null) {
                throw new AiClientException("Groq API returned null response");
            }

            JsonNode contentNode = response
                    .path("choices")
                    .path(0)
                    .path("message")
                    .path("content");

            if (contentNode.isMissingNode() || contentNode.asText().isBlank()) {
                log.warn("Groq response missing content field: {}", response.toPrettyString());
                throw new AiClientException("Groq API returned empty content");
            }

            return contentNode.asText();
        } catch (AiClientException e) {
            throw e;
        } catch (Exception e) {
            log.warn("Groq API error", e);
            throw new AiClientException("Groq API error", e);
        }
    }
}
