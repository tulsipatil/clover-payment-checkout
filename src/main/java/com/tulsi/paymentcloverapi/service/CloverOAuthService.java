package com.tulsi.paymentcloverapi.service;

import com.tulsi.paymentcloverapi.config.CloverProperties;
import com.tulsi.paymentcloverapi.dto.CloverTokenRequest;
import com.tulsi.paymentcloverapi.dto.CloverTokenResponse;
import com.tulsi.paymentcloverapi.entity.MerchantToken;
import com.tulsi.paymentcloverapi.exception.CloverApiException;
import com.tulsi.paymentcloverapi.repository.MerchantTokenRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

/** Clover OAuth2 Authorization Code flow: build the authorize URL, exchange the code for tokens, persist them. */
@Service
@RequiredArgsConstructor
@Slf4j
public class CloverOAuthService {

    private final RestTemplate restTemplate;
    private final CloverProperties cloverProperties;
    private final MerchantTokenRepository merchantTokenRepository;

    public String buildAuthorizeUrl() {
        return UriComponentsBuilder.fromUriString(cloverProperties.oauthAuthorizeUrl())
                .queryParam("client_id", cloverProperties.appId())
                .queryParam("redirect_uri", cloverProperties.redirectUri())
                .build()
                .toUriString();
    }

    public MerchantToken exchangeCodeForToken(String code, String merchantId) {
        CloverTokenRequest requestBody = new CloverTokenRequest(
                cloverProperties.appId(), cloverProperties.appSecret(), code);

        CloverTokenResponse tokenResponse;
        try {
            tokenResponse = restTemplate.postForObject(
                    cloverProperties.oauthTokenUrl(), requestBody, CloverTokenResponse.class);
        } catch (RestClientException ex) {
            log.error("Clover OAuth token exchange failed", ex);
            throw new CloverApiException(HttpStatus.BAD_GATEWAY,
                    "Failed to exchange authorization code with Clover: " + ex.getMessage(), ex);
        }

        if (tokenResponse == null || tokenResponse.accessToken() == null) {
            throw new CloverApiException(HttpStatus.BAD_GATEWAY, "Clover returned an empty token response");
        }

        MerchantToken token = merchantTokenRepository.findByMerchantId(merchantId)
                .orElseGet(MerchantToken::new);
        token.setMerchantId(merchantId);
        token.setAccessToken(tokenResponse.accessToken());
        token.setRefreshToken(tokenResponse.refreshToken());
        token.setAccessTokenExpiresAt(toInstant(tokenResponse.accessTokenExpiration()));
        token.setRefreshTokenExpiresAt(toInstant(tokenResponse.refreshTokenExpiration()));
        token.setUpdatedAt(Instant.now());
        if (token.getCreatedAt() == null) {
            token.setCreatedAt(Instant.now());
        }

        MerchantToken saved = merchantTokenRepository.save(token);
        log.info("Stored Clover access token for merchant {}", merchantId);
        return saved;
    }

    /** Single-merchant prototype: just grab whichever merchant connected most recently. */
    public MerchantToken getActiveMerchantToken() {
        return merchantTokenRepository.findFirstByOrderByUpdatedAtDesc()
                .orElseThrow(() -> new CloverApiException(HttpStatus.UNAUTHORIZED,
                        "No Clover merchant is connected yet. Visit /oauth/connect to authorize this app."));
    }

    private Instant toInstant(Long epochSeconds) {
        if (epochSeconds == null) {
            return null;
        }
        // Clover returns these as epoch seconds, not millis
        return Instant.ofEpochSecond(epochSeconds);
    }
}
