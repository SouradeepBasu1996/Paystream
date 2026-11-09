package com.brainstudio.paystream.account.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CreditRequest(@NotNull String accountNumber,
                            @NotBlank String transactionId,
                            @Positive BigDecimal amount) {
}
