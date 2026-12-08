package com.microbank.loans.dto;

import java.math.BigDecimal;

public record LoanDto(
        String mobileNumber,
        String loanNumber,
        String loanType,
        BigDecimal totalLoan,
        BigDecimal amountPaid,
        BigDecimal outstandingAmount
) {
}
