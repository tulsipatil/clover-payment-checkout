package com.tulsi.paymentcloverapi.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Local log of every checkout attempt and its outcome. */
@Entity
@Table(name = "transaction_log")
@Getter
@Setter
@NoArgsConstructor
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String merchantId;

    private String orderId;

    private String paymentId;

    @Column(nullable = false)
    private Long amount;

    private String description;

    @Column(nullable = false)
    private String status;

    @Column(length = 1024)
    private String errorMessage;

    @Column(nullable = false)
    private Instant createdAt;

    public Transaction(String merchantId, String orderId, String paymentId, Long amount,
            String description, String status, String errorMessage) {
        this.merchantId = merchantId;
        this.orderId = orderId;
        this.paymentId = paymentId;
        this.amount = amount;
        this.description = description;
        this.status = status;
        this.errorMessage = errorMessage;
        this.createdAt = Instant.now();
    }
}
