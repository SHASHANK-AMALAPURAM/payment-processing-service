package com.hulkhiretech.payments.service.impl;

import java.util.UUID;

import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.constant.ErrorCodeEnum;
import com.hulkhiretech.payments.constant.TransactionStatusEnum;
import com.hulkhiretech.payments.dto.TransactionDTO;
import com.hulkhiretech.payments.entity.TransactionEntity;
import com.hulkhiretech.payments.exception.PaymentProcessingException;
import com.hulkhiretech.payments.http.HttpRequest;
import com.hulkhiretech.payments.http.HttpServiceEngine;
import com.hulkhiretech.payments.paypalprovider.PPOrderRes;
import com.hulkhiretech.payments.pojo.CreatePaymentReq;
import com.hulkhiretech.payments.pojo.InitiatePaymentReq;
import com.hulkhiretech.payments.pojo.PaymentResponse;
import com.hulkhiretech.payments.repository.interfaces.TransactionRepository;
import com.hulkhiretech.payments.service.PaymentStatusService;
import com.hulkhiretech.payments.service.helper.PPCaptureOrderHelper;
import com.hulkhiretech.payments.service.helper.PPCreateOrderHelper;
import com.hulkhiretech.payments.service.interfaces.PaymentService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

	private final PaymentStatusService paymentStatusService;

	private final TransactionRepository transactionRepository;

	private final ModelMapper modelMapper;

	private final PPCreateOrderHelper ppCreateOrderHelper;
	
	private final PPCaptureOrderHelper ppCaptureOrderHelper;
	

	private final HttpServiceEngine httpServiceEngine;

	@Override
	public PaymentResponse createPayment(CreatePaymentReq createPaymentReq) {
		log.info("createPayment service called");

		// create all fields from CreatePaymentReq and set to TransactionDTO using Builder pattern
		TransactionDTO transactionDTO = TransactionDTO.builder()
				.userId(createPaymentReq.getUserId())
				.paymentMethodId(createPaymentReq.getPaymentMethodId())
				.providerId(createPaymentReq.getProviderId())
				.paymentTypeId(createPaymentReq.getPaymentTypeId())
				.amount(createPaymentReq.getAmount())
				.currency(createPaymentReq.getCurrency())
				.merchantTransactionReference(createPaymentReq.getMerchantTransactionReference())

				.txnReference(generateTxnReference())
				.txnStatusId(1) // Created
				.build();

		log.info("Created TransactionDTO: {}", transactionDTO);

		TransactionDTO response = paymentStatusService.processStatus(transactionDTO);
		log.info("Received response from PaymentStatusService: {}", response);

		PaymentResponse paymentResponse = new PaymentResponse();
		paymentResponse.setTxnReference(response.getTxnReference());
		paymentResponse.setTxnStatusId(response.getTxnStatusId());
		log.info("Mapped PaymentResponse: {}", paymentResponse);

		return paymentResponse;
	}

	private String generateTxnReference() {
		return UUID.randomUUID().toString();
	}

	@Override
	public PaymentResponse initiatePayment(String txnReference, 
			InitiatePaymentReq initiatePaymentReq) {
		log.info("initiatePayment service called for txnReference={}", txnReference);

		TransactionEntity txnEntity = transactionRepository.getTransactionByTxnReference(
				txnReference);
		log.info("Fetched TransactionEntity from repository: {}", txnEntity);
		TransactionDTO transactionDTO = modelMapper.map(txnEntity, TransactionDTO.class);

		// Update status to Initiated
		transactionDTO.setTxnStatusId(2); // Update status to Initiated
		transactionDTO = paymentStatusService.processStatus(transactionDTO);
		log.info("Received response from PaymentStatusService: {}", transactionDTO);

		// Make HTTP call

		// prepare HTTP request
		HttpRequest httpRequest = ppCreateOrderHelper.prepareHttpRequest(
				transactionDTO, initiatePaymentReq);
		log.info("Prepared HTTP request for PayPal: {}", httpRequest);

		// make call
		try {
			ResponseEntity<String> httpResponse = httpServiceEngine.makeHttpCall(httpRequest);
			log.info("Received HTTP response from PayPal: {}", httpResponse);

			PPOrderRes response = ppCreateOrderHelper.processHttpResponse(httpResponse);
			log.info("Processed HTTP response into PPOrderRes: {}", response);

			//update as PENDING -as this is success

			transactionDTO.setTxnStatusId(3); // Update status to Success
			transactionDTO.setProviderReference(response.getOrderId());
			paymentStatusService.processStatus(transactionDTO);

			PaymentResponse paymentResponse = new PaymentResponse();
			paymentResponse.setTxnReference(transactionDTO.getTxnReference());
			paymentResponse.setTxnStatusId(transactionDTO.getTxnStatusId());
			paymentResponse.setProviderReference(response.getOrderId());
			paymentResponse.setRedirectUrl(response.getRedirectUrl());

			return paymentResponse;

		} catch (PaymentProcessingException e) {
			log.error("Error during HTTP call to PayPal: {}", e.getMessage(), e);

			processFailedStatus(transactionDTO, 
					e.getErrorCode(), 
					e.getErrorMessage());

			throw e; // rethrow the exception after updating status
		} catch (Exception e) {

			// Update status to Failed
			log.error("Unexpected error during HTTP call to PayPal", e);
			processFailedStatus(transactionDTO, 
					ErrorCodeEnum.ERROR_PROCESSING_CREATE_ORDER.getErrorCode(), 
					ErrorCodeEnum.ERROR_PROCESSING_CREATE_ORDER.getErrorMessage());

			throw new PaymentProcessingException(
					ErrorCodeEnum.ERROR_PROCESSING_CREATE_ORDER.getErrorCode(),
					ErrorCodeEnum.ERROR_PROCESSING_CREATE_ORDER.getErrorMessage(),
					HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	private void processFailedStatus(TransactionDTO transactionDTO, 
			String errorCode, String errorMessage) {

		// Update status to Failed
		transactionDTO.setTxnStatusId(6); // Update status to Failed
		transactionDTO.setErrorCode(errorCode);
		transactionDTO.setErrorMessage(errorMessage);

		paymentStatusService.processStatus(transactionDTO);
	}

	/**
	 * Get Txn From DB
	 * Update DB to APPROVED
	 * Make HTTP call to provider to capture payment
	 * If capture call success, update DB to SUCCESS, else no action (recon will handle)
	 */
	@Override
	public PaymentResponse capturePayment(String txnReference) {
		log.info("capturePayment service called");

		TransactionEntity txnEntity = transactionRepository.getTransactionByTxnReference(
				txnReference);
		log.info("Fetched TransactionEntity from repository: {}", txnEntity);
		TransactionDTO transactionDTO = modelMapper.map(txnEntity, TransactionDTO.class);
		log.info("Mapped TransactionDTO: {}", transactionDTO);

		transactionDTO.setTxnStatusId(TransactionStatusEnum.APPROVED.getId()); // Update status to Initiated
		transactionDTO = paymentStatusService.processStatus(transactionDTO);
		log.info("Received response from PaymentStatusService: {}", transactionDTO);

		// Make HTTP call

		// prepare HTTP request
		HttpRequest httpRequest = ppCaptureOrderHelper.prepareHttpRequest(
				transactionDTO, txnReference);
		log.info("Prepared HTTP request for PayPal: {}", httpRequest);

		try {
			ResponseEntity<String> httpResponse = httpServiceEngine.makeHttpCall(httpRequest);
			log.info("Received HTTP response from PayPal: {}", httpResponse);

			PPOrderRes response = ppCaptureOrderHelper.processHttpResponse(httpResponse);
			log.info("Processed HTTP response into PPOrderRes: {}", response);

			//update as PENDING -as this is success

			transactionDTO.setTxnStatusId(TransactionStatusEnum.SUCCESS.getId()); // Update status to Success
			transactionDTO.setProviderReference(response.getOrderId());
			paymentStatusService.processStatus(transactionDTO);

			PaymentResponse paymentResponse = new PaymentResponse();
			paymentResponse.setTxnReference(transactionDTO.getTxnReference());
			paymentResponse.setTxnStatusId(transactionDTO.getTxnStatusId());
			paymentResponse.setProviderReference(response.getOrderId());

			return paymentResponse;

		} catch (PaymentProcessingException e) {
			log.error("Error during HTTP call to PayPal: {}", e.getMessage(), e);

			// Dont update status to Failed
			throw e; // rethrow the exception after updating status
		} catch (Exception e) {

			// Dont update status to Failed
			log.error("Unexpected error during HTTP call to PayPal", e);

			throw new PaymentProcessingException(
					ErrorCodeEnum.ERROR_PROCESSING_CREATE_ORDER.getErrorCode(),
					ErrorCodeEnum.ERROR_PROCESSING_CREATE_ORDER.getErrorMessage(),
					HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

}
