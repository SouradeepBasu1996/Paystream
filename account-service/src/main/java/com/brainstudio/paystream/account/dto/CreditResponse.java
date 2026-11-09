package com.brainstudio.paystream.account.dto;

import com.brainstudio.paystream.account.model.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;

public record CreditResponse(Long ledgerId,
                             String accountNumber,
                             BigDecimal amount,
                             TransactionType transactionType,
                             Instant timeStamp) {
}
