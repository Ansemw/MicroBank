package com.microbank.accounts.controller;

import com.microbank.accounts.dto.CustomerDto;
import com.microbank.accounts.exception.InvalidRequestException;
import com.microbank.accounts.service.ICustomerService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/customer")
@RequiredArgsConstructor
@Validated
public class CustomerController {

    private final ICustomerService customerService;

    @GetMapping
    public ResponseEntity<CustomerDto> getCustomer(@RequestParam(required = false)  @Pattern(regexp="(^$|[0-9]{10})",message = "Mobile number must be 10 digits")String mobileNumber,
    @RequestParam(required = false) @Email String email){
        CustomerDto customerDto=null;
        if(mobileNumber != null && !mobileNumber.isEmpty())
            customerDto = customerService.getCustomerByMobileNumber(mobileNumber);
        else if (email != null && !email.isEmpty()) {
            customerDto = customerService.getCustomerByEmail(email);
        }
        else throw new InvalidRequestException("Mobile number or email is required");
        return ResponseEntity.ok().body(customerDto);

    }

    @PostMapping
    public ResponseEntity<CustomerDto> createCustomer(@RequestBody @Valid CustomerDto customerDto){
        CustomerDto createdCustomer = customerService.createCustomer(customerDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdCustomer);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerDto>  updateCustomer(@RequestBody @Valid CustomerDto customerDto, @PathVariable Long id){
        CustomerDto updatedCustomer = customerService.updateCustomer(customerDto, id);
        return ResponseEntity.ok().body(updatedCustomer);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCustomer(@PathVariable Long id){
        customerService.deleteCustomer(id);
        return ResponseEntity.ok().body("Customer deleted");
    }

    @DeleteMapping
    public ResponseEntity<String> deleteCustomer(@RequestParam @NotBlank @Pattern(regexp = "(^$|[0-9]{10})", message = "Mobile number must be 10 digits") String mobileNumber){
        customerService.deleteByMobileNumber(mobileNumber);
        return ResponseEntity.ok().body("Customer deleted");

    }
}
