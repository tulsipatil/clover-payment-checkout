package com.tulsi.paymentcloverapi.controller;

import com.tulsi.paymentcloverapi.dto.CheckoutRequest;
import com.tulsi.paymentcloverapi.dto.CheckoutResponse;
import com.tulsi.paymentcloverapi.dto.CloverChargeResponse;
import com.tulsi.paymentcloverapi.entity.MerchantToken;
import com.tulsi.paymentcloverapi.entity.Transaction;
import com.tulsi.paymentcloverapi.exception.CloverApiException;
import com.tulsi.paymentcloverapi.repository.TransactionRepository;
import com.tulsi.paymentcloverapi.service.CloverOAuthService;
import com.tulsi.paymentcloverapi.service.CloverOrderService;
import com.tulsi.paymentcloverapi.service.CloverPaymentService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Checkout flow: create order, add line item, tokenize card, charge it, log the result. */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {

    private final CloverOAuthService cloverOAuthService;
    private final CloverOrderService cloverOrderService;
    private final CloverPaymentService cloverPaymentService;
    private final TransactionRepository transactionRepository;

    @PostMapping("/checkout")
    public CheckoutResponse checkout(@Valid @RequestBody CheckoutRequest request) {
        MerchantToken token = cloverOAuthService.getActiveMerchantToken();
        String orderId = null;

        try {
            orderId = cloverOrderService.createOrder(token);
            cloverOrderService.addLineItem(token, orderId, request.description(), request.amount());

            String sourceToken = cloverPaymentService.tokenizeCard(request.card());
            CloverChargeResponse charge = cloverPaymentService.createCharge(
                    request.amount(), sourceToken, orderId);

            String status = charge.status() != null ? charge.status() : "unknown";
            Transaction transaction = new Transaction(token.getMerchantId(), orderId, charge.id(),
                    request.amount(), request.description(), status, null);
            transactionRepository.save(transaction);

            return new CheckoutResponse(transaction.getId(), orderId, charge.id(), status,
                    "Payment " + status);
        } catch (CloverApiException ex) {
            Transaction transaction = new Transaction(token.getMerchantId(), orderId, null,
                    request.amount(), request.description(), "error", ex.getMessage());
            transactionRepository.save(transaction);
            throw ex;
        }
    }

    @GetMapping("/transactions")
    public List<Transaction> listTransactions() {
        return transactionRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    @GetMapping("/transactions/{id}")
    public Transaction getTransaction(@PathVariable Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new CloverApiException(HttpStatus.NOT_FOUND, "Transaction " + id + " not found"));
    }
}
