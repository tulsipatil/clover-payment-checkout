package com.tulsi.paymentcloverapi.dto;

/** Body sent to Clover's /v1/tokens endpoint to turn raw card details into a clv_ source token. */
public record CloverTokenizeRequest(CardDetails card) {
}
