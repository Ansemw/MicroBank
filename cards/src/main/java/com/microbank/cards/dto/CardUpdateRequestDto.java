package com.microbank.cards.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record CardUpdateRequestDto(

        @NotBlank(message = "Card type cannot be blank")
        String cardType,

        @NotNull(message = "Total limit is required")
        @Positive(message = "Total limit must be greater than zero")
        Integer totalLimit,

        @NotNull(message = "Amount used is required")
        @PositiveOrZero(message = "Amount used cannot be negative")
        Integer amountUsed
) {
}
