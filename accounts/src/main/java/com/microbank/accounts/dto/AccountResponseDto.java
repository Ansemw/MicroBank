package com.microbank.accounts.dto;

import com.microbank.accounts.entity.Customer;

import java.math.BigDecimal;

public record AccountResponseDto(

        Long customerId,

        Long accountNumber,

        String accountType,

        String branchAddress,

        String currency,

        BigDecimal balance
){

}

