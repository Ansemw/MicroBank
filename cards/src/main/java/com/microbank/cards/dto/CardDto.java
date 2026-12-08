package com.microbank.cards.dto;

public record CardDto(
        String mobileNumber,
        String cardNumber,
        String cardType,
        int totalLimit,
        int amountUsed,
        int availableAmount
) {
}
