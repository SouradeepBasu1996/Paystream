package com.brainstudio.paystream.fraud.model;

import java.math.BigDecimal;

public record PaymentEvent(BigDecimal amount,
                           Status status,
                           String fromAccountNumber,
                           String transactionReference) {
}
