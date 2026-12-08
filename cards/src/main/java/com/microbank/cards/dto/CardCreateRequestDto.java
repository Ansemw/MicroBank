package com.microbank.cards.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public record CardCreateRequestDto(

        @NotBlank(message = "mobile number can't be blank")
        @Pattern(regexp = "(^$|[0-9]{10})", message = "Mobile number must be 10 digits")
        String mobileNumber,

        @NotBlank(message = "Card type cannot be blank")
        String cardType,

        @NotNull(message = "Total limit is required")
        @Positive(message = "Total limit must be greater than zero")
        Integer totalLimit
) {
}
