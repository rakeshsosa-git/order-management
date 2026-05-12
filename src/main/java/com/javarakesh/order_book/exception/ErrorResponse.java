package com.javarakesh.order_book.exception;

import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

public record ErrorResponse(
        String message,
        HttpStatus status,
        LocalDateTime timestamp
) {
    public ErrorResponse(String message, HttpStatus status) {
        this(message, status, LocalDateTime.now());
    }
}
