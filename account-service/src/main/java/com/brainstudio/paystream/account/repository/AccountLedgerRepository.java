package com.brainstudio.paystream.account.repository;

import com.brainstudio.paystream.account.model.AccountLedger;
import com.brainstudio.paystream.account.model.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountLedgerRepository extends JpaRepository<AccountLedger, Long> {

    Optional<AccountLedger> findByTransactionIdAndTransactionType(String transactionId, TransactionType transactionType);
}
