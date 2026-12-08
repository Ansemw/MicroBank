package com.microbank.accounts.controller;

import com.microbank.accounts.dto.AccountBranchUpdateDto;
import com.microbank.accounts.dto.AccountCreateRequestDto;
import com.microbank.accounts.dto.AccountResponseDto;
import com.microbank.accounts.entity.Account;
import com.microbank.accounts.service.IAccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/account")
@RequiredArgsConstructor
@Validated
public class AccountsController {

private final IAccountService accountService;

@PostMapping
public ResponseEntity<AccountResponseDto> createAccount(@RequestBody @Valid AccountCreateRequestDto accountCreateRequestDto) {

    AccountResponseDto savedAccount = accountService.createAccount(accountCreateRequestDto);
    return ResponseEntity.status(HttpStatus.CREATED).body(savedAccount);
}

@PutMapping("/{accountNumber}")
public ResponseEntity<AccountResponseDto> updateAccountBranch( @PathVariable Long accountNumber
        ,@RequestBody @Valid AccountBranchUpdateDto accountBranchUpdateDto) {
    AccountResponseDto updatedAccount= accountService.updateAccountBranch(accountBranchUpdateDto, accountNumber);
    return ResponseEntity.status(HttpStatus.OK).body(updatedAccount);
}

@GetMapping("/{accountNumber}")
public ResponseEntity<AccountResponseDto> getAccount(@PathVariable Long accountNumber) {
    AccountResponseDto accountResponseDto = accountService.getAccount(accountNumber);
    return ResponseEntity.status(HttpStatus.OK).body(accountResponseDto);
}

@GetMapping("/customer/{customerId}")
public ResponseEntity<List<AccountResponseDto>> getAccountsByCustomerId(@PathVariable Long customerId) {
    List<AccountResponseDto> accounts = accountService.getAccountsByCustomerId(customerId);
    return ResponseEntity.status(HttpStatus.OK).body(accounts);
}

@DeleteMapping("/{accountNumber}")
public ResponseEntity<String> deleteAccount(@PathVariable Long accountNumber) {
    accountService.deleteAccount(accountNumber);
    return ResponseEntity.status(HttpStatus.OK).body("Account deleted");
}
}
