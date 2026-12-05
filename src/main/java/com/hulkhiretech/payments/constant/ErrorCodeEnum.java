package com.hulkhiretech.payments.constant;

import lombok.Getter;

@Getter
public enum ErrorCodeEnum {

    GENERIC_ERROR("20000", "Generic error, please try after some time"),
    UNABLE_TO_CONNECT_TO_EXTERNAL_SERVICE("20001", "Unable to connect to external service, please try after some time"),
    INVALID_PAYPAL_PROVIDER_RESPONSE("20002", "Received invalid response from PayPal provider"),
    ERROR_PROCESSING_CREATE_ORDER("20003", "Error processing create order request"),
    TRANSACTION_UPDATE_FAILED("20004", "Failed to update transaction status"),
    DUPLICATE_STATUS_UPDATE("20005", "Duplicate status update, transaction already has the same status"),
    FINAL_STATUS_UPDATE_NOT_ALLOWED("20006", "Final status update not allowed, transaction already has a final status");

    private final String errorCode;
    private final String errorMessage;

    ErrorCodeEnum(String errorCode, String errorMessage) {
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }

}