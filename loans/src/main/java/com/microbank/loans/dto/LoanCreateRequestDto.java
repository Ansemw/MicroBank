package com.microbank.loans.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public record LoanCreateRequestDto(

        @NotBlank(message = "mobile number can't be blank")
        @Pattern(regexp = "(^$|[0-9]{10})", message = "Mobile number must be 10 digits")
        String mobileNumber,

        @NotBlank(message = "Loan type cannot be blank")
        String loanType,

        @NotNull(message = "Total loan is required")
        @Positive(message = "Total loan must be greater than zero")
        Integer totalLoan
) {
}
