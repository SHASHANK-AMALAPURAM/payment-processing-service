package com.hulkhiretech.payments.exception;

import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.ToString;

/**
 * Runtime exception used across the PayPal provider service to carry an
 * error code, human-readable message and an HTTP status.
 */
@Getter
@ToString
public class PaymentProcessingException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String errorCode;
    private final String errorMessage;
    private final HttpStatus httpStatus;

    public PaymentProcessingException(
    		String errorCode, 
    		String errorMessage, 
    		HttpStatus httpStatus) {
        super(errorMessage);
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.httpStatus = httpStatus;
    }

}
