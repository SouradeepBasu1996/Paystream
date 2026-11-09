package com.brainstudio.paystream.transaction.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(String transactionReference,
                              String fromAccountNumber,
                              String toAccountNumber,
                              String status,
                              Instant timeOfCreation,
                              BigDecimal amount,
                              String currency) {
}
