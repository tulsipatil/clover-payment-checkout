package com.tulsi.paymentcloverapi.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

/** Raw test-card details from the checkout form, used only to tokenize via Clover's Ecommerce API. */
public record CardDetails(
        @NotBlank String number,
        @NotBlank @JsonProperty("exp_month") String expMonth,
        @NotBlank @JsonProperty("exp_year") String expYear,
        @NotBlank String cvv) {
}
