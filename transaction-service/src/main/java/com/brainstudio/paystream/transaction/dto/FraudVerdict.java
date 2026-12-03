package com.brainstudio.paystream.transaction.dto;

import com.brainstudio.paystream.transaction.model.Status;

import java.math.BigDecimal;

public record FraudVerdict(String transactionReference,
                           String fromAccountNumber,
                           BigDecimal amount,
                           Status status) {
}
