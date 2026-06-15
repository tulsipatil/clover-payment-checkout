package com.tulsi.paymentcloverapi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Subset of the fields returned by Clover's create-order endpoint */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CloverOrderResponse(String id) {
}
