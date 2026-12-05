package com.hulkhiretech.payments.paypalprovider;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonInclude;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PPOrderRes {

	private String orderId;

	private String paypalStatus;

	private String redirectUrl;
}
