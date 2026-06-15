package com.tulsi.paymentcloverapi.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/** A failed Clover API call, with the HTTP status to return to our own client. */
@Getter
public class CloverApiException extends RuntimeException {

    private final HttpStatus status;

    public CloverApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public CloverApiException(HttpStatus status, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
    }
}
