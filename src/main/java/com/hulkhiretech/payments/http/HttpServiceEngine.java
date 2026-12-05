package com.hulkhiretech.payments.http;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

import com.hulkhiretech.payments.constant.ErrorCodeEnum;
import com.hulkhiretech.payments.exception.PaymentProcessingException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Component responsible for making HTTP calls. Method is intentionally left
 * without implementation per instructions.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class HttpServiceEngine {

	private final RestClient restClient;

	/**
	 * Make an HTTP call and return the response as a String.
	 * No implementation provided here on purpose.
	 * @param httpRequest 
	 *
	 * @return response as String, or null if not implemented
	 */
	public ResponseEntity<String> makeHttpCall(HttpRequest httpRequest) {
		log.info("HttpServiceEngine.makeHttpCall() called - no implementation provided");

		try {
			ResponseEntity<String> httpResponse = restClient.method(httpRequest.getHttpMethod())
					.uri(httpRequest.getUrl())
					.headers(restClientHttpHeaders -> restClientHttpHeaders
							.addAll(httpRequest.getHttpHeaders())) 
					.body(httpRequest.getBody())
					.retrieve()   
					.toEntity(String.class);
			log.info("HTTP call successful, response={}", httpResponse);

			return httpResponse;

		} catch (HttpClientErrorException | HttpServerErrorException e) {
			log.error("HTTP error during call: status code={}, response body={}", 
					e.getStatusCode(), e.getResponseBodyAsString(), e);
			
			
			// if server is 503 or 504, then throw PaypalProviderException
			if (e.getStatusCode() == HttpStatus.SERVICE_UNAVAILABLE || 
					e.getStatusCode() == HttpStatus.GATEWAY_TIMEOUT) {
				log.error("PayPal service is unavailable or gateway timed out");
				throw new PaymentProcessingException(
						ErrorCodeEnum.UNABLE_TO_CONNECT_TO_EXTERNAL_SERVICE.getErrorCode(),
						ErrorCodeEnum.UNABLE_TO_CONNECT_TO_EXTERNAL_SERVICE.getErrorMessage(),
						HttpStatus.valueOf(e.getStatusCode().value()));
			}
			
			// create object of ResponseEntity with error details and return it instead of null
			ResponseEntity<String> errorResponse = ResponseEntity
					.status(e.getStatusCode())
					.body(e.getResponseBodyAsString());
			log.info("Returning error response: {}", errorResponse);
			
			return errorResponse;
		} catch (Exception e) {
			log.error("Unexpected error during HTTP call", e);
			
			throw new PaymentProcessingException(
					ErrorCodeEnum.UNABLE_TO_CONNECT_TO_EXTERNAL_SERVICE.getErrorCode(),
					ErrorCodeEnum.UNABLE_TO_CONNECT_TO_EXTERNAL_SERVICE.getErrorMessage(),
					HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

}
