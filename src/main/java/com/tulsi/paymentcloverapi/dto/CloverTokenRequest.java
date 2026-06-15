package com.tulsi.paymentcloverapi.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Body sent to Clover's /oauth/v2/token endpoint to exchange an auth code for tokens. */
public record CloverTokenRequest(
        @JsonProperty("client_id") String clientId,
        @JsonProperty("client_secret") String clientSecret,
        String code) {
}
