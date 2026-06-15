package com.tulsi.paymentcloverapi.dto;

/** Response body for POST /api/checkout. */
public record CheckoutResponse(
        Long transactionId,
        String orderId,
        String paymentId,
        String status,
        String message) {
}
