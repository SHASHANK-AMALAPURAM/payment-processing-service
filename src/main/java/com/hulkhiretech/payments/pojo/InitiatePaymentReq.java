package com.hulkhiretech.payments.pojo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request POJO for initiating a payment.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InitiatePaymentReq {

    /**
     * URL to redirect the user to after successful payment approval.
     */
    private String returnUrl;

    /**
     * URL to redirect the user to if the payment is cancelled.
     */
    private String cancelUrl;

}
