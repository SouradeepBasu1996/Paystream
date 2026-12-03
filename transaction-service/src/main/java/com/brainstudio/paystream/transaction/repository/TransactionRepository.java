package com.brainstudio.paystream.transaction.repository;

import com.brainstudio.paystream.transaction.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction,Long> {

    Optional<Transaction> findByIdempotencyKey(String idempotencyKey);
    Boolean existsByIdempotencyKey(String idempotencyKey);
    Optional<Transaction> findByTransactionReference(String transactionReference);
}
