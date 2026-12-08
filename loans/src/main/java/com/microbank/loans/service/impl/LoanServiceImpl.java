package com.microbank.loans.service.impl;

import com.microbank.loans.dto.LoanCreateRequestDto;
import com.microbank.loans.dto.LoanDto;
import com.microbank.loans.dto.LoanUpdateRequestDto;
import com.microbank.loans.entity.Loan;
import com.microbank.loans.exception.AlreadyExistsException;
import com.microbank.loans.exception.InvalidRequestException;
import com.microbank.loans.exception.ResourceNotFoundException;
import com.microbank.loans.repository.LoanRepository;
import com.microbank.loans.service.ILoanService;
import com.microbank.loans.util.MappingUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class LoanServiceImpl implements ILoanService {

    private final LoanRepository loanRepository;

    @Override
    @Transactional
    public LoanDto createLoan(LoanCreateRequestDto loanCreateRequestDto) {

        if (loanRepository.findByMobileNumber(loanCreateRequestDto.mobileNumber()).isPresent())
            throw new AlreadyExistsException("Loan with mobile number already exists");
        if (loanRepository.existsByLoanNumber(loanCreateRequestDto.loanNumber()))
            throw new AlreadyExistsException("Loan with loan number already exists");
        Loan inputLoan = MappingUtil.toLoanEntity(loanCreateRequestDto);
        inputLoan.setAmountPaid(BigDecimal.ZERO);
        inputLoan.setOutstandingAmount(inputLoan.getTotalLoan());
        Loan savedLoan = loanRepository.save(inputLoan);
        return MappingUtil.toLoanDto(savedLoan);
    }

    @Override
    public LoanDto getLoan(String mobileNumber) {
        return MappingUtil.toLoanDto(findLoan(mobileNumber));
    }

    @Override
    @Transactional
    public LoanDto updateLoan(LoanUpdateRequestDto loanUpdateRequestDto, String mobileNumber) {

        Loan existingLoan = findLoan(mobileNumber);
        if (loanUpdateRequestDto.amountPaid().compareTo(loanUpdateRequestDto.totalLoan()) > 0)
            throw new InvalidRequestException("Amount paid cannot exceed total loan");
        existingLoan.setLoanType(loanUpdateRequestDto.loanType());
        existingLoan.setTotalLoan(loanUpdateRequestDto.totalLoan());
        existingLoan.setAmountPaid(loanUpdateRequestDto.amountPaid());
        existingLoan.setOutstandingAmount(existingLoan.getOutstandingAmount().subtract(loanUpdateRequestDto.amountPaid()));
        Loan updatedLoan = loanRepository.save(existingLoan);
        return MappingUtil.toLoanDto(updatedLoan);
    }

    @Override
    @Transactional
    public void deleteLoan(String mobileNumber) {
        loanRepository.delete(findLoan(mobileNumber));
    }

    private Loan findLoan(String mobileNumber) {
        return loanRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> new ResourceNotFoundException("mobileNumber", mobileNumber));
    }
}
