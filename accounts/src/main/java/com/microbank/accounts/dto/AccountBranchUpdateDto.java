package com.microbank.accounts.dto;

import jakarta.validation.constraints.NotBlank;

public record AccountBranchUpdateDto(

        @NotBlank(message = "The account branch can't be valid")
        String Branch
) {
}
