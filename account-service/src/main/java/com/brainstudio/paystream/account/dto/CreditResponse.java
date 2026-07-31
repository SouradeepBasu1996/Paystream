package com.brainstudio.paystream.account.dto;

import com.brainstudio.paystream.account.model.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;

public record CreditResponse(Long ledgerId,
                             Long accountId,
                             BigDecimal amount,
                             TransactionType transactionType,
                             Instant timeStamp) {
}
