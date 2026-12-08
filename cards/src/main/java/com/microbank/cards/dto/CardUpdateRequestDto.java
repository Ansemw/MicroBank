package com.microbank.cards.dto;

import com.microbank.cards.validation.NumericBigDecimalDeserializer;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import tools.jackson.databind.annotation.JsonDeserialize;

import java.math.BigDecimal;

public record CardUpdateRequestDto(

        @NotBlank(message = "Card type cannot be blank")
        String cardType,

        @NotNull(message = "Total limit is required")
        @Positive(message = "Total limit must be greater than zero")
        @Digits(integer = 17, fraction = 2, message = "At most 17 digits and 2 decimal places are allowed")
        @JsonDeserialize(using = NumericBigDecimalDeserializer.class)
        BigDecimal totalLimit,

        @NotNull(message = "Amount used is required")
        @PositiveOrZero(message = "Amount used cannot be negative")
        @Digits(integer = 17, fraction = 2, message = "At most 17 digits and 2 decimal places are allowed")
        @JsonDeserialize(using = NumericBigDecimalDeserializer.class)
        BigDecimal amountUsed
) {
}
