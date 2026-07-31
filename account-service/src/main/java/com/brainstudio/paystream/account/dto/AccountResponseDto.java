package com.brainstudio.paystream.account.dto;

import java.math.BigDecimal;

public record AccountResponseDto(Long id,
                                 String accountNumber,
                                 String currency,
                                 BigDecimal balance) {
}
