package com.tulsi.paymentcloverapi.repository;

import com.tulsi.paymentcloverapi.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
}
