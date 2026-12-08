package com.microbank.accounts.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CustomerDto(

        @JsonProperty(access =  JsonProperty.Access.READ_ONLY)
        Long customerId,

         @NotBlank(message = "Name cannot be blank")
         String name,

         @NotBlank(message = "Email cannot be blank")
         @Email(message = "Enter a valid email")
         String email,

         @NotBlank(message = "mobile number can't be blank")
         @Pattern(regexp = "(^$|[0-9]{10})", message = "Mobile number must be 10 digits")
         String mobileNumber
) {
}
