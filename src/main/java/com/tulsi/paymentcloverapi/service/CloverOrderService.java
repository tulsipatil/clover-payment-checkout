package com.tulsi.paymentcloverapi.service;

import com.tulsi.paymentcloverapi.config.CloverProperties;
import com.tulsi.paymentcloverapi.dto.CloverOrderResponse;
import com.tulsi.paymentcloverapi.entity.MerchantToken;
import com.tulsi.paymentcloverapi.exception.CloverApiException;
import com.tulsi.paymentcloverapi.util.CloverHttpUtil;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

/** Clover Orders API v3 - create an order and attach a line item, using the merchant's OAuth token. */
@Service
@RequiredArgsConstructor
@Slf4j
public class CloverOrderService {

    private final RestTemplate restTemplate;
    private final CloverProperties cloverProperties;

    /** Creates a new open order and returns its Clover order id. */
    public String createOrder(MerchantToken token) {
        String url = cloverProperties.apiBaseUrl() + "/v3/merchants/" + token.getMerchantId() + "/orders";
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(
                Map.of("state", "open"), CloverHttpUtil.bearerHeaders(token.getAccessToken()));

        try {
            ResponseEntity<CloverOrderResponse> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, CloverOrderResponse.class);
            CloverOrderResponse body = response.getBody();
            if (body == null || body.id() == null) {
                throw new CloverApiException(org.springframework.http.HttpStatus.BAD_GATEWAY,
                        "Clover create-order response did not contain an order id");
            }
            log.info("Created Clover order {} for merchant {}", body.id(), token.getMerchantId());
            return body.id();
        } catch (HttpStatusCodeException ex) {
            throw CloverHttpUtil.wrap(ex, "Create order");
        }
    }

    /** Adds a single line item (name + price in cents) to an existing order. */
    public void addLineItem(MerchantToken token, String orderId, String name, long priceInCents) {
        String url = cloverProperties.apiBaseUrl() + "/v3/merchants/" + token.getMerchantId()
                + "/orders/" + orderId + "/line_items";
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(
                Map.of("name", name, "price", priceInCents),
                CloverHttpUtil.bearerHeaders(token.getAccessToken()));

        try {
            restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);
            log.info("Added line item '{}' ({} cents) to order {}", name, priceInCents, orderId);
        } catch (HttpStatusCodeException ex) {
            throw CloverHttpUtil.wrap(ex, "Add line item");
        }
    }
}
