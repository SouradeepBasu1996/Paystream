package com.brainstudio.paystream.account.dto;

import com.brainstudio.paystream.account.model.HolderType;

public record HolderDto(Long customerId,
                        String name,
                        HolderType holderType) {
}
