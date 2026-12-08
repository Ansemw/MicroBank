package com.microbank.accounts.service.impl;

import com.microbank.accounts.dto.AccountBranchUpdateDto;
import com.microbank.accounts.dto.AccountCreateRequestDto;
import com.microbank.accounts.dto.AccountResponseDto;
import com.microbank.accounts.entity.Account;
import com.microbank.accounts.entity.Customer;
import com.microbank.accounts.exception.ResourceNotFoundException;
import com.microbank.accounts.repository.AccountRepository;
import com.microbank.accounts.repository.CustomerRepository;
import com.microbank.accounts.service.IAccountService;
import com.microbank.accounts.util.MappingUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;

@Service
@Transactional(readOnly=true)
@RequiredArgsConstructor
public class AccountServiceImpl implements IAccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    @Override
    @Transactional
    public AccountResponseDto createAccount(AccountCreateRequestDto accountCreateRequestDto) {

        Customer inputCustomer = customerRepository.findById(accountCreateRequestDto.customerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "customerId", accountCreateRequestDto.customerId().toString()));
        Account inputAccount = MappingUtil.toAccountEntity(accountCreateRequestDto, inputCustomer);
        long randomAccNum;
        do {
            randomAccNum = 1000000000L + new Random().nextInt(900000000);
        } while (accountRepository.existsById(randomAccNum));
        inputAccount.setAccountNumber(randomAccNum);
        inputAccount.setBalance(BigDecimal.ZERO);
        Account savedAccount = accountRepository.save(inputAccount);
        return MappingUtil.toAccountDto(savedAccount);
    }

    @Override
    @Transactional
    public AccountResponseDto updateAccountBranch(AccountBranchUpdateDto accountBranchUpdateDto, Long accountNumber) {

        Account inputAccount = accountRepository.findById(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "accountNumber", accountNumber.toString()));
        inputAccount.setBranchAddress(accountBranchUpdateDto.Branch());
        Account updatedAccount = accountRepository.save(inputAccount);

        return MappingUtil.toAccountDto(updatedAccount);
    }

    @Override
    public AccountResponseDto getAccount(Long accountNumber) {

        Account account = accountRepository.findById(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "accountNumber", accountNumber.toString()));
        return MappingUtil.toAccountDto(account);
    }

    @Override
    @Transactional
    public void deleteAccount(Long accountNumber) {
        if(!accountRepository.existsById(accountNumber))
            throw new ResourceNotFoundException("accountNumber", accountNumber.toString());
        accountRepository.deleteById(accountNumber);
    }

    @Override
    public List<AccountResponseDto> getAccountsByCustomerId(Long customerId) {

        if(!customerRepository.existsById(customerId))
            throw new ResourceNotFoundException("customerId", customerId.toString());
        return accountRepository.findByCustomerId(customerId).stream()
                .map(MappingUtil::toAccountDto)
                .toList();
    }
}
