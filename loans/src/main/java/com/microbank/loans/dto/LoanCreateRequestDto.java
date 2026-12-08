package com.microbank.loans.dto;

import com.microbank.loans.validation.NumericBigDecimalDeserializer;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import tools.jackson.databind.annotation.JsonDeserialize;

import java.math.BigDecimal;

public record LoanCreateRequestDto(

        @NotBlank(message = "mobile number can't be blank")
        @Pattern(regexp = "(^$|[0-9]{10})", message = "Mobile number must be 10 digits")
        String mobileNumber,

        @NotBlank(message = "Loan number can't be blank")
        @Pattern(regexp = "(^$|[0-9]{12})", message = "Loan number must be 12 digits")
        String loanNumber,

        @NotBlank(message = "Loan type cannot be blank")
        String loanType,

        @NotNull(message = "Total loan is required")
        @Positive(message = "Total loan must be greater than zero")
        @Digits(integer = 17, fraction = 2, message = "At most 17 digits and 2 decimal places are allowed")
        @JsonDeserialize(using = NumericBigDecimalDeserializer.class)
        BigDecimal totalLoan
) {
}
