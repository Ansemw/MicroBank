package com.microbank.accounts.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record AccountCreateRequestDto(

        @NotNull(message = "need a valid customer id")
        Long customerId,

        @NotBlank(message = "Account type cannot be blank")
        String accountType,

        @NotBlank(message = "Branch Address can't be blank")
        String branchAddress,

        @NotBlank(message = "Currency can't be blank")
        String currency

) {
}
