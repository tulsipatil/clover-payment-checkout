package com.tulsi.paymentcloverapi.controller;

import com.tulsi.paymentcloverapi.config.CloverProperties;
import com.tulsi.paymentcloverapi.entity.MerchantToken;
import com.tulsi.paymentcloverapi.exception.CloverApiException;
import com.tulsi.paymentcloverapi.service.CloverOAuthService;
import java.net.URI;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

/** /oauth/connect redirects to Clover; /oauth/callback handles the code Clover sends back. */
@RestController
@RequiredArgsConstructor
@Slf4j
public class OAuthController {

    private final CloverOAuthService cloverOAuthService;
    private final CloverProperties cloverProperties;

    @GetMapping("/oauth/connect")
    public ResponseEntity<Void> connect() {
        String authorizeUrl = cloverOAuthService.buildAuthorizeUrl();
        log.info("Redirecting merchant to Clover authorize URL: {}", authorizeUrl);
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(authorizeUrl))
                .build();
    }

    @GetMapping("/oauth/callback")
    public ResponseEntity<Void> callback(
            @RequestParam(required = false) String code,
            @RequestParam(name = "merchant_id", required = false) String merchantId,
            @RequestParam(required = false) String error) {

        UriComponentsBuilder redirect = UriComponentsBuilder.fromUriString(cloverProperties.frontendUrl());

        if (error != null || code == null || merchantId == null) {
            log.warn("Clover OAuth callback missing code/merchant_id (error={})", error);
            redirect.queryParam("connected", "false");
        } else {
            cloverOAuthService.exchangeCodeForToken(code, merchantId);
            redirect.queryParam("connected", "true").queryParam("merchant_id", merchantId);
        }

        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(redirect.build().toUriString()))
                .build();
    }

    @GetMapping("/oauth/status")
    public Map<String, Object> status() {
        try {
            MerchantToken token = cloverOAuthService.getActiveMerchantToken();
            return Map.of("connected", true, "merchantId", token.getMerchantId());
        } catch (CloverApiException ex) {
            return Map.of("connected", false);
        }
    }
}
