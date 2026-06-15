package com.tulsi.paymentcloverapi.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Body sent to Clover's /v1/charges endpoint to actually move money using a source token. */
public record CloverChargeRequest(
        long amount,
        String currency,
        String source,
        @JsonProperty("order_id") String orderId) {
}
