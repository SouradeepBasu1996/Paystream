package com.brainstudio.paystream.transaction.dto;

import java.math.BigDecimal;

public record PaymentRequest(String fromAccountNumber,
                             String toAccountNumber,
                             BigDecimal amount,
                             String currency) {
}
