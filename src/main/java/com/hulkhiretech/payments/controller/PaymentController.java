package com.hulkhiretech.payments.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hulkhiretech.payments.pojo.CreatePaymentReq;
import com.hulkhiretech.payments.pojo.InitiatePaymentReq;
import com.hulkhiretech.payments.pojo.PaymentResponse;
import com.hulkhiretech.payments.service.interfaces.PaymentService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/v1/payments")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {

	private final PaymentService paymentService;

	@PostMapping
	public ResponseEntity<PaymentResponse> createPayment(
			@RequestBody CreatePaymentReq createPaymentReq) {
		log.info("createPayment controller called "
				+ "createPaymentReq={}", createPaymentReq);
		
		PaymentResponse paymentResponse = paymentService.createPayment(
				createPaymentReq);
		
		log.info("createPayment controller response "
				+ "paymentResponse={}", paymentResponse);
		
		return ResponseEntity.ok(paymentResponse);
	}

	@PostMapping("/{txnReference}/initiate")
	public ResponseEntity<PaymentResponse> initiatePayment(@PathVariable String txnReference, 
			@RequestBody InitiatePaymentReq initiatePaymentReq) {
		log.info("initiatePayment controller called for "
				+ "txnReference={}|initiatePaymentReq={}", 
				txnReference, initiatePaymentReq);
		PaymentResponse response = paymentService.initiatePayment(txnReference, initiatePaymentReq);
		log.info("initiatePayment controller response for "
				+ "txnReference={}|response={}", 
				txnReference, response);
		
		return ResponseEntity.ok(response);
	}

	@PostMapping("/{txnReference}/capture")
	public ResponseEntity<PaymentResponse> capturePayment(@PathVariable String txnReference) {
		log.info("capturePayment controller called for txnReference={}", txnReference);
		
		PaymentResponse capturePayment = paymentService.capturePayment(txnReference);
		
		log.info("capturePayment controller response for txnReference={}|response={}", 
				txnReference, capturePayment);
		
		return ResponseEntity.ok(capturePayment);
	}

}
