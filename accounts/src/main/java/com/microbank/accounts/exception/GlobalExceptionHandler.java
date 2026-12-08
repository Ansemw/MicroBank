package com.microbank.accounts.exception;

import com.microbank.accounts.dto.ErrorResponseDto;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AlreadyExistsException.class)
    public ResponseEntity<ErrorResponseDto> handleAlreadyExistsException(AlreadyExistsException exception,
                                                                         WebRequest webRequest) {
        ErrorResponseDto errorResponseDto=new ErrorResponseDto(webRequest.getDescription(false)
                , HttpStatus.BAD_REQUEST
                , exception.getMessage()
                , LocalDateTime.now());
        return new ResponseEntity<>(errorResponseDto, HttpStatus.BAD_REQUEST);

    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleResourceNotFoundException(ResourceNotFoundException exception,
                                                                         WebRequest webRequest) {
        ErrorResponseDto errorResponseDto=new ErrorResponseDto(webRequest.getDescription(false)
                , HttpStatus.NOT_FOUND
                , exception.getMessage()
                , LocalDateTime.now());
        return new ResponseEntity<>(errorResponseDto, HttpStatus.NOT_FOUND);

    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleInvalidMethodArgumentException(MethodArgumentNotValidException exception, WebRequest webRequest)  {

        Map<String, String> errorMap = new HashMap<>();
        List<FieldError> fieldErrors = exception.getBindingResult().getFieldErrors();
        fieldErrors.forEach(fieldError -> errorMap.put(fieldError.getField(), fieldError.getDefaultMessage()));
        return ResponseEntity.badRequest().body(errorMap);
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ErrorResponseDto> handleInvalidRequestException(InvalidRequestException exception, WebRequest webRequest)  {

        ErrorResponseDto errorResponseDto=new ErrorResponseDto(webRequest.getDescription(false)
                , HttpStatus.BAD_REQUEST
                , exception.getMessage()
                , LocalDateTime.now());
        return ResponseEntity.badRequest().body(errorResponseDto);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponseDto> handleConstraintViolationException(ConstraintViolationException exception, WebRequest webRequest)  {

        ErrorResponseDto errorResponseDto=new ErrorResponseDto(webRequest.getDescription(false)
                , HttpStatus.BAD_REQUEST
                , exception.getMessage()
                , LocalDateTime.now());
        return ResponseEntity.badRequest().body(errorResponseDto);
    }
    @ExceptionHandler({MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class,
            HttpMessageNotReadableException.class})
    public ResponseEntity<ErrorResponseDto> handleBadRequestException(Exception exception, WebRequest webRequest)  {

        // parser and conversion messages expose internals, so they are replaced
        String message = switch (exception) {
            case MethodArgumentTypeMismatchException mismatch -> "Invalid value for parameter: " + mismatch.getName();
            case HttpMessageNotReadableException unreadable -> "Request body is missing or malformed";
            default -> exception.getMessage();
        };
        ErrorResponseDto errorResponseDto=new ErrorResponseDto(webRequest.getDescription(false)
                , HttpStatus.BAD_REQUEST
                , message
                , LocalDateTime.now());
        return ResponseEntity.badRequest().body(errorResponseDto);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleException(Exception exception,
                                                                         WebRequest webRequest) {
        ErrorResponseDto errorResponseDto=new ErrorResponseDto(webRequest.getDescription(false)
                , HttpStatus.INTERNAL_SERVER_ERROR
                , exception.getMessage()
                , LocalDateTime.now());
        return new ResponseEntity<>(errorResponseDto, HttpStatus.INTERNAL_SERVER_ERROR);

    }
}
