package com.example.hotelbooking.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidAiSearchFiltersException extends RuntimeException {
    public InvalidAiSearchFiltersException(String message) {
        super(message);
    }

    public InvalidAiSearchFiltersException(String message, Throwable cause) {
        super(message, cause);
    }
}
