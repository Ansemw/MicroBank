package com.microbank.loans.service;

import com.microbank.loans.dto.LoanCreateRequestDto;
import com.microbank.loans.dto.LoanDto;
import com.microbank.loans.dto.LoanUpdateRequestDto;

public interface ILoanService {

    LoanDto createLoan(LoanCreateRequestDto loanCreateRequestDto);
    LoanDto getLoan(String mobileNumber);
    LoanDto updateLoan(LoanUpdateRequestDto loanUpdateRequestDto, String mobileNumber);
    void deleteLoan(String mobileNumber);
}
