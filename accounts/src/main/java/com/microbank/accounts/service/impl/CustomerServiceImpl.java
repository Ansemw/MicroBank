package com.microbank.accounts.service.impl;

import com.microbank.accounts.dto.CustomerDto;
import com.microbank.accounts.entity.Customer;
import com.microbank.accounts.exception.AlreadyExistsException;
import com.microbank.accounts.exception.ResourceNotFoundException;
import com.microbank.accounts.repository.CustomerRepository;
import com.microbank.accounts.service.ICustomerService;
import com.microbank.accounts.util.MappingUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomerServiceImpl implements ICustomerService {

    private final CustomerRepository customerRepository;

    @Override
    @Transactional
    public CustomerDto createCustomer(CustomerDto customerDto) {

       if(customerRepository.findByEmail(customerDto.email()).isPresent())
           throw new AlreadyExistsException("Customer with email already exists");
       if(customerRepository.findByMobileNumber(customerDto.mobileNumber()).isPresent())
           throw new AlreadyExistsException("Customer with mobile number already exists");
        Customer inputCustomer = MappingUtil.toCustomerEntity(customerDto);
        Customer savedCustomer = customerRepository.save(inputCustomer);
        return MappingUtil.toCustomerDto(savedCustomer);

    }

    @Override
    @Transactional
    public CustomerDto updateCustomer(CustomerDto customerDto, Long id) {

       Customer existingCustomer = customerRepository.findById(id)
               .orElseThrow(() -> new ResourceNotFoundException("customerId", id.toString()));
        if(customerRepository.findByEmail(customerDto.email())
                .filter(other -> !other.getCustomerId().equals(id)).isPresent())
            throw new AlreadyExistsException("Customer with email already exists");
        if(customerRepository.findByMobileNumber(customerDto.mobileNumber())
                .filter(other -> !other.getCustomerId().equals(id)).isPresent())
            throw new AlreadyExistsException("Customer with mobile number already exists");
        existingCustomer.setEmail(customerDto.email());
        existingCustomer.setName(customerDto.name());
        existingCustomer.setMobileNumber(customerDto.mobileNumber());
       Customer updatedCustomer=customerRepository.save(existingCustomer);
       return MappingUtil.toCustomerDto(updatedCustomer);

    }

    @Override
    public CustomerDto getCustomerByEmail(String email) {
        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(()-> new ResourceNotFoundException("email", email));
        return MappingUtil.toCustomerDto(customer);
    }

    @Override
    public CustomerDto getCustomerByMobileNumber(String mobileNumber) {
        Customer customer = customerRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(()-> new ResourceNotFoundException("mobileNumber", mobileNumber));
        return MappingUtil.toCustomerDto(customer);
    }

    @Override
    @Transactional
    public void deleteCustomer(Long id) {
        if(customerRepository.findById(id).isEmpty())
            throw new ResourceNotFoundException("customerId", id.toString());
        customerRepository.deleteById(id);

    }

    @Override
    @Transactional
    public void deleteByMobileNumber(String mobileNumber) {

        Customer deletedCustomer = customerRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(()-> new ResourceNotFoundException("mobileNumber", mobileNumber));
        customerRepository.deleteById(deletedCustomer.getCustomerId());

    }
}
