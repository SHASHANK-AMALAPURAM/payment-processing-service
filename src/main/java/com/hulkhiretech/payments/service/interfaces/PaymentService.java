package com.hulkhiretech.payments.service.interfaces;

import com.hulkhiretech.payments.pojo.CreatePaymentReq;
import com.hulkhiretech.payments.pojo.InitiatePaymentReq;
import com.hulkhiretech.payments.pojo.PaymentResponse;

/**
 * Service interface for payment operations.
 * Methods intentionally have no parameters or business logic as requested.
 */
public interface PaymentService {

	PaymentResponse createPayment(CreatePaymentReq createPaymentReq);

	PaymentResponse initiatePayment(String txnReference, 
    		InitiatePaymentReq initiatePaymentReq);

	PaymentResponse capturePayment(String txnReference);

}
