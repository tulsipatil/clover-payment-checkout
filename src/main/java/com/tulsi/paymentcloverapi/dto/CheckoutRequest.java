package com.tulsi.paymentcloverapi.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Request body for POST /api/checkout - amount is in cents. */
public record CheckoutRequest(
        @NotNull @Positive Long amount,
        @NotBlank String description,
        @Valid @NotNull CardDetails card) {
}
