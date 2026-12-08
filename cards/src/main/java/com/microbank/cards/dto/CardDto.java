package com.microbank.cards.dto;

import java.math.BigDecimal;

public record CardDto(
        String mobileNumber,
        String cardNumber,
        String cardType,
        BigDecimal totalLimit,
        BigDecimal amountUsed,
        BigDecimal availableAmount
) {
}
