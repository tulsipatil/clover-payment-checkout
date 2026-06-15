package com.tulsi.paymentcloverapi.util;

import com.tulsi.paymentcloverapi.exception.CloverApiException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.client.HttpStatusCodeException;

/** Small shared helpers for talking to Clover's REST APIs via RestTemplate. */
public final class CloverHttpUtil {

    private CloverHttpUtil() {
    }

    public static HttpHeaders bearerHeaders(String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);
        return headers;
    }

    /** Wraps a failed Clover call into a CloverApiException, keeping the original status + body. */
    public static CloverApiException wrap(HttpStatusCodeException ex, String context) {
        HttpStatus status = HttpStatus.resolve(ex.getStatusCode().value());
        if (status == null) {
            status = HttpStatus.BAD_GATEWAY;
        }
        String body = ex.getResponseBodyAsString();
        String message = context + " failed (" + ex.getStatusCode() + "): "
                + (body.isBlank() ? ex.getMessage() : body);
        return new CloverApiException(status, message, ex);
    }
}
