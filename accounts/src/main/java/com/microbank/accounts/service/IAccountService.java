package com.microbank.accounts.service;

import com.microbank.accounts.dto.AccountBranchUpdateDto;
import com.microbank.accounts.dto.AccountCreateRequestDto;
import com.microbank.accounts.dto.AccountResponseDto;

import java.util.List;

public interface IAccountService {

    AccountResponseDto createAccount(AccountCreateRequestDto accountCreateRequestDto);
    AccountResponseDto updateAccountBranch(AccountBranchUpdateDto accountBranchUpdateDto, Long accountNumber);
    AccountResponseDto getAccount(Long accountNumber);
    void deleteAccount(Long accountNumber);
    List<AccountResponseDto> getAccountsByCustomerId(Long customerId);
}
