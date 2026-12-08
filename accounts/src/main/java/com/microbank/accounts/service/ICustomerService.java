package com.microbank.accounts.service;

import com.microbank.accounts.dto.CustomerDto;
import com.microbank.accounts.entity.Customer;

public interface ICustomerService {

    CustomerDto createCustomer(CustomerDto customerDto);
    CustomerDto updateCustomer(CustomerDto customerDto, Long id);
    CustomerDto getCustomerByEmail(String email);
    CustomerDto getCustomerByMobileNumber(String email);

    void deleteCustomer(Long id);
    void deleteByMobileNumber(String mobileNumber);

}
