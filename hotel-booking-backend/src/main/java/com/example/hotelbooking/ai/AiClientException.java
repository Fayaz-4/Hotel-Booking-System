 package com.example.hotelbooking.ai;

/**
 * Custom exception used when an AI provider fails
 * to generate a response.
 *
 * This can happen due to:
 * - API errors
 * - network failures
 * - rate limits
 * - invalid responses
 */
public class AiClientException extends RuntimeException {

    private String errorCode;

    public AiClientException(String message) {
        super(message);
    }

    public AiClientException(String message, Throwable cause) {
        super(message, cause);
    }

    public AiClientException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public AiClientException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}