package com.tulsi.paymentcloverapi.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Response from Clover's /oauth/v2/token endpoint. */
public record CloverTokenResponse(
        @JsonProperty("access_token") String accessToken,
        @JsonProperty("access_token_expiration") Long accessTokenExpiration,
        @JsonProperty("refresh_token") String refreshToken,
        @JsonProperty("refresh_token_expiration") Long refreshTokenExpiration) {
}
