package com.tulsi.paymentcloverapi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Response from Clover's /v1/tokens endpoint - id is the clv_... source token. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CloverTokenizeResponse(String id) {
}
