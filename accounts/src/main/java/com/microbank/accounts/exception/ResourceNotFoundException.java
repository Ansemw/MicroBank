package com.microbank.accounts.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String fieldName, String fieldValue) {
        super("Resource not found with fieldName: " + fieldName + " and fieldValue: " + fieldValue);
    }
}
