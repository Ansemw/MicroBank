package com.microbank.loans.util;

import com.microbank.loans.dto.LoanCreateRequestDto;
import com.microbank.loans.dto.LoanDto;
import com.microbank.loans.entity.Loan;

public final class MappingUtil {

    private MappingUtil() {
    }

    public static LoanDto toLoanDto(Loan loan) {
        if (loan == null) {
            return null;
        }
        return new LoanDto(
                loan.getMobileNumber(),
                loan.getLoanNumber(),
                loan.getLoanType(),
                loan.getTotalLoan(),
                loan.getAmountPaid(),
                loan.getOutstandingAmount()
        );
    }

    // amountPaid and outstandingAmount are not client input, so the caller must set them
    public static Loan toLoanEntity(LoanCreateRequestDto loanCreateRequestDto) {
        if (loanCreateRequestDto == null) {
            return null;
        }
        Loan loan = new Loan();
        loan.setMobileNumber(loanCreateRequestDto.mobileNumber());
        loan.setLoanNumber(loanCreateRequestDto.loanNumber());
        loan.setLoanType(loanCreateRequestDto.loanType());
        loan.setTotalLoan(loanCreateRequestDto.totalLoan());
        return loan;
    }
}
