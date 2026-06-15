package com.tulsi.paymentcloverapi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Response from Clover's /v1/charges endpoint. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CloverChargeResponse(String id, String status) {
}
