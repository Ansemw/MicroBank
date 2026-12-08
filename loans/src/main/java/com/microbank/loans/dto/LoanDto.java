package com.microbank.loans.dto;

public record LoanDto(
        String mobileNumber,
        String loanNumber,
        String loanType,
        int totalLoan,
        int amountPaid,
        int outstandingAmount
) {
}
