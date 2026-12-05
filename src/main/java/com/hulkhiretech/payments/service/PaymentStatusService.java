package com.hulkhiretech.payments.service;

import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.dto.TransactionDTO;
import com.hulkhiretech.payments.service.factory.TxnStatusFactory;
import com.hulkhiretech.payments.service.interfaces.TxnStatusProcessor;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentStatusService {

	private final TxnStatusFactory txnStatusFactory;
	
    /**
     * Process a payment status string. No business logic as requested.
     *
     * @param transactionDTO the status to process
     * @return simple message indicating the method was called
     */
    public TransactionDTO processStatus(TransactionDTO transactionDTO) {
        log.info("processStatus called with status={}", transactionDTO);
        
        TxnStatusProcessor processor = txnStatusFactory.getStatusProcessor(
        		transactionDTO.getTxnStatusId());
        log.info("Processor obtained "
        		+ "processor: {}", processor.getClass().getSimpleName());
        
        TransactionDTO txnDto = processor.processStatus(transactionDTO);
        log.info("Processor response: {}", txnDto);
        
        return txnDto;
    }

}
