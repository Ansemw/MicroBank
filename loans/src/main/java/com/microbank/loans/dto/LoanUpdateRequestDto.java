package com.microbank.loans.dto;

import com.microbank.loans.validation.NumericBigDecimalDeserializer;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import tools.jackson.databind.annotation.JsonDeserialize;

import java.math.BigDecimal;

public record LoanUpdateRequestDto(

        @NotBlank(message = "Loan type cannot be blank")
        String loanType,

        @NotNull(message = "Total loan is required")
        @Positive(message = "Total loan must be greater than zero")
        @Digits(integer = 17, fraction = 2, message = "At most 17 digits and 2 decimal places are allowed")
        @JsonDeserialize(using = NumericBigDecimalDeserializer.class)
        BigDecimal totalLoan,

        @NotNull(message = "Amount paid is required")
        @PositiveOrZero(message = "Amount paid cannot be negative")
        @Digits(integer = 17, fraction = 2, message = "At most 17 digits and 2 decimal places are allowed")
        @JsonDeserialize(using = NumericBigDecimalDeserializer.class)
        BigDecimal amountPaid
) {
}
