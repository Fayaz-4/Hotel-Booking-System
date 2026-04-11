package com.example.hotelbooking.exception;

/**
 * Thrown when a caller exceeds the configured rate limit for an AI endpoint.
 */
public class RateLimitExceededException extends RuntimeException {

    public RateLimitExceededException(String message) {
        super(message);
    }
}

