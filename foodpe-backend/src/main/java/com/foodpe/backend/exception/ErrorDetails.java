package com.foodpe.backend.exception;

import java.time.LocalDateTime;

/**
 * A simple record (or class) to structure consistent error responses for the API.
 */
public record ErrorDetails(
    LocalDateTime timestamp,
    String message,
    int status,
    String path
) {}
