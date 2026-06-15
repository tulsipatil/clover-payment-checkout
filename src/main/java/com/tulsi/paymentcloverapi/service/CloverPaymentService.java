package com.tulsi.paymentcloverapi.service;

import com.tulsi.paymentcloverapi.config.CloverProperties;
import com.tulsi.paymentcloverapi.dto.CardDetails;
import com.tulsi.paymentcloverapi.dto.CloverChargeRequest;
import com.tulsi.paymentcloverapi.dto.CloverChargeResponse;
import com.tulsi.paymentcloverapi.dto.CloverTokenizeRequest;
import com.tulsi.paymentcloverapi.dto.CloverTokenizeResponse;
import com.tulsi.paymentcloverapi.exception.CloverApiException;
import com.tulsi.paymentcloverapi.util.CloverHttpUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

/**
 * Clover Ecommerce (Pay) API - separate PAKMS key pair from the OAuth token.
 * Tokenize (public key) turns the raw card into a one-time clv_... token so we
 * never store/log card numbers; charge (private key) then moves the money.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CloverPaymentService {

    private final RestTemplate restTemplate;
    private final CloverProperties cloverProperties;

    public String tokenizeCard(CardDetails card) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("apikey", cloverProperties.ecommPublicKey());

        HttpEntity<CloverTokenizeRequest> entity = new HttpEntity<>(new CloverTokenizeRequest(card), headers);

        try {
            CloverTokenizeResponse response = restTemplate.postForObject(
                    cloverProperties.ecommTokenUrl(), entity, CloverTokenizeResponse.class);
            if (response == null || response.id() == null) {
                throw new CloverApiException(HttpStatus.BAD_GATEWAY, "Clover tokenize response did not contain an id");
            }
            log.info("Tokenized card as {}", response.id());
            return response.id();
        } catch (HttpStatusCodeException ex) {
            throw CloverHttpUtil.wrap(ex, "Tokenize card");
        }
    }

    public CloverChargeResponse createCharge(long amountInCents, String source, String orderId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(cloverProperties.ecommPrivateKey());

        CloverChargeRequest body = new CloverChargeRequest(amountInCents, "usd", source, orderId);
        HttpEntity<CloverChargeRequest> entity = new HttpEntity<>(body, headers);

        try {
            CloverChargeResponse response = restTemplate.postForObject(
                    cloverProperties.ecommChargeUrl(), entity, CloverChargeResponse.class);
            if (response == null) {
                throw new CloverApiException(HttpStatus.BAD_GATEWAY, "Clover charge response was empty");
            }
            log.info("Created charge {} with status {} for order {}", response.id(), response.status(), orderId);
            return response;
        } catch (HttpStatusCodeException ex) {
            throw CloverHttpUtil.wrap(ex, "Create charge");
        }
    }
}
