package com.tulsi.paymentcloverapi.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "clover")
public record CloverProperties(
        String appId,
        String appSecret,
        String redirectUri,
        String oauthAuthorizeUrl,
        String oauthTokenUrl,
        String apiBaseUrl,
        String ecommPublicKey,
        String ecommPrivateKey,
        String ecommTokenUrl,
        String ecommChargeUrl,
        String frontendUrl) {
}
