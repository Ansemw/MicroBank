package com.microbank.loans.controller;

import com.microbank.loans.dto.LoanCreateRequestDto;
import com.microbank.loans.dto.LoanDto;
import com.microbank.loans.dto.LoanUpdateRequestDto;
import com.microbank.loans.service.ILoanService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/loan")
@RequiredArgsConstructor
@Validated
public class LoanController {

    private static final String MOBILE_REGEX = "[0-9]{10}";
    private static final String MOBILE_MESSAGE = "Mobile number must be 10 digits";

    private final ILoanService loanService;

    @PostMapping
    public ResponseEntity<LoanDto> createLoan(@RequestBody @Valid LoanCreateRequestDto loanCreateRequestDto) {
        LoanDto savedLoan = loanService.createLoan(loanCreateRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedLoan);
    }

    @GetMapping
    public ResponseEntity<LoanDto> getLoan(
            @RequestParam @Pattern(regexp = MOBILE_REGEX, message = MOBILE_MESSAGE) String mobileNumber) {
        return ResponseEntity.ok(loanService.getLoan(mobileNumber));
    }

    @PutMapping
    public ResponseEntity<LoanDto> updateLoan(
            @RequestParam @Pattern(regexp = MOBILE_REGEX, message = MOBILE_MESSAGE) String mobileNumber,
            @RequestBody @Valid LoanUpdateRequestDto loanUpdateRequestDto) {
        return ResponseEntity.ok(loanService.updateLoan(loanUpdateRequestDto, mobileNumber));
    }

    @DeleteMapping
    public ResponseEntity<String> deleteLoan(
            @RequestParam @Pattern(regexp = MOBILE_REGEX, message = MOBILE_MESSAGE) String mobileNumber) {
        loanService.deleteLoan(mobileNumber);
        return ResponseEntity.ok("Loan deleted");
    }
}
