package com.microbank.loans.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record LoanUpdateRequestDto(

        @NotBlank(message = "Loan type cannot be blank")
        String loanType,

        @NotNull(message = "Total loan is required")
        @Positive(message = "Total loan must be greater than zero")
        Integer totalLoan,

        @NotNull(message = "Amount paid is required")
        @PositiveOrZero(message = "Amount paid cannot be negative")
        Integer amountPaid
) {
}
