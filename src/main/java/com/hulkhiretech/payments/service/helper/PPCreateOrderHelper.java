package com.hulkhiretech.payments.service.helper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.constant.ErrorCodeEnum;
import com.hulkhiretech.payments.dto.TransactionDTO;
import com.hulkhiretech.payments.exception.PaymentProcessingException;
import com.hulkhiretech.payments.http.HttpRequest;
import com.hulkhiretech.payments.paypalprovider.PPCreateOrderReq;
import com.hulkhiretech.payments.paypalprovider.PPErrorResponse;
import com.hulkhiretech.payments.paypalprovider.PPOrderRes;
import com.hulkhiretech.payments.pojo.InitiatePaymentReq;
import com.hulkhiretech.payments.util.JsonUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class PPCreateOrderHelper {
	
	private static final String PAYER_ACTION_REQUIRED = "PAYER_ACTION_REQUIRED";
	private final JsonUtil jsonUtil;
	
	@Value("${paypal.provider.create-order.url}")
	private String createOrderUrl;
	
	public HttpRequest prepareHttpRequest(
			TransactionDTO transactionDTO, 
			InitiatePaymentReq initiatePaymentReq) {
		
		HttpHeaders ourCustomHeaders = new HttpHeaders();
		ourCustomHeaders.setContentType(MediaType.APPLICATION_JSON);
		
		String requestBodyJson = prepareRequestBody(
				transactionDTO, initiatePaymentReq);
		log.info("Prepared request body JSON: {}", requestBodyJson);
		
		
		HttpRequest httpRequest = HttpRequest.builder()   
				.httpMethod(HttpMethod.POST)
				.url(createOrderUrl)
				.httpHeaders(ourCustomHeaders)
				.body(requestBodyJson)
				.build();
		return httpRequest;
	}


	private String prepareRequestBody(TransactionDTO transactionDTO, 
			InitiatePaymentReq initiatePaymentReq) {
		
		PPCreateOrderReq ppCreateOrderReq = new PPCreateOrderReq();
		
		ppCreateOrderReq.setAmount(transactionDTO.getAmount().doubleValue());
		ppCreateOrderReq.setCurrency(transactionDTO.getCurrency());
		
		ppCreateOrderReq.setReturnUrl(initiatePaymentReq.getReturnUrl());
		ppCreateOrderReq.setCancelUrl(initiatePaymentReq.getCancelUrl());
		
		String reqJson = jsonUtil.toJson(ppCreateOrderReq);
		log.info("Prepared PPCreateOrderReq JSON: {}", reqJson);
				
		return reqJson;
	}


	public PPOrderRes processHttpResponse(ResponseEntity<String> httpResponse) {

		log.info("Processing HTTP response: status code={}, body={}", 
				httpResponse.getStatusCode(), httpResponse.getBody());

		if (httpResponse.getStatusCode().is2xxSuccessful()) {
			PPOrderRes responseObj = jsonUtil.fromJson(
					httpResponse.getBody(), PPOrderRes.class);
			log.info("Parsed PPOrderResponse: {}", responseObj);

			if(responseObj.getOrderId() != null 
					&& responseObj.getPaypalStatus() != null 
					&& responseObj.getPaypalStatus().equals(PAYER_ACTION_REQUIRED)) {// SUCCESS response
				log.info("Valid PayPalProvider response. "
						+ "Contains required fields and status is PAYER_ACTION_REQUIRED");

				return responseObj;
			}
			
			log.error("Unexpected response from PayPal: missing required fields or status is not PAYER_ACTION_REQUIRED");
			throw new PaymentProcessingException(
					ErrorCodeEnum.INVALID_PAYPAL_PROVIDER_RESPONSE.getErrorCode(),
					ErrorCodeEnum.INVALID_PAYPAL_PROVIDER_RESPONSE.getErrorMessage(),
					HttpStatus.BAD_GATEWAY);
		}
		
		log.error("Failed to create order. PayPal responded with status code: {}, body: {}", 
				httpResponse.getStatusCode(), httpResponse.getBody());
		
		// if 4xx, or 5xx 
		if (httpResponse.getStatusCode().is4xxClientError() 
				|| httpResponse.getStatusCode().is5xxServerError()) {
			log.error("PayPal responded with error status code: {}, body: {}", 
					httpResponse.getStatusCode(), httpResponse.getBody());
			
			PPErrorResponse errorResponse = jsonUtil.fromJson(
					httpResponse.getBody(), PPErrorResponse.class);
			log.info("Parsed PaypalErrorResponse: {}", errorResponse);
			
			if(errorResponse != null 
					&& errorResponse.getErrorCode() != null) {
				log.info("Valid PayPalProvider error response. ");
				
				throw new PaymentProcessingException(
						errorResponse.getErrorCode(),
						errorResponse.getErrorMessage(),
						HttpStatus.valueOf(httpResponse.getStatusCode().value()));
				
			}
			log.error("PayPal error response is missing expected fields 'name' or 'error'");
			
		}
		
		log.error("Received unexpected HTTP status code from PayPal: {}, body: {}", 
				httpResponse.getStatusCode(), httpResponse.getBody());
		// 1xx, 3xx, not valid error response.
		throw new PaymentProcessingException(
				ErrorCodeEnum.INVALID_PAYPAL_PROVIDER_RESPONSE.getErrorCode(),
				ErrorCodeEnum.INVALID_PAYPAL_PROVIDER_RESPONSE.getErrorMessage(),
				HttpStatus.BAD_GATEWAY);
	}


}
