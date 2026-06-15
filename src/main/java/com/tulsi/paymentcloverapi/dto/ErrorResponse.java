package com.tulsi.paymentcloverapi.dto;

import java.time.Instant;

/** Structured error body returned by {@code GlobalExceptionHandler}. */
public record ErrorResponse(Instant timestamp, int status, String error, String message) {

    public static ErrorResponse of(int status, String error, String message) {
        return new ErrorResponse(Instant.now(), status, error, message);
    }
}
