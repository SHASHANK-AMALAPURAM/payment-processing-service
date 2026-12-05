package com.hulkhiretech.payments.service.interfaces;

import com.hulkhiretech.payments.dto.TransactionDTO;

/**
 * Processor interface for transaction status handling.
 */
public interface TxnStatusProcessor {

    /**
     * Process transaction status.
     * @param transactionDTO 
     *
     * @return a string result (no business logic required)
     */
	TransactionDTO processStatus(TransactionDTO transactionDTO);

}
