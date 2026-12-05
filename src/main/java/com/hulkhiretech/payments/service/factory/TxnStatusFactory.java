package com.hulkhiretech.payments.service.factory;

import org.springframework.stereotype.Component;
import org.springframework.context.ApplicationContext;

import lombok.RequiredArgsConstructor;

import lombok.extern.slf4j.Slf4j;

import com.hulkhiretech.payments.service.interfaces.TxnStatusProcessor;
import com.hulkhiretech.payments.service.impl.processor.CreatedStatusProcessor;
import com.hulkhiretech.payments.service.impl.processor.InitiatedStatusProcessor;
import com.hulkhiretech.payments.service.impl.processor.PendingStatusProcessor;
import com.hulkhiretech.payments.service.impl.processor.ApprovedStatusProcessor;
import com.hulkhiretech.payments.service.impl.processor.SuccessStatusProcessor;
import com.hulkhiretech.payments.service.impl.processor.FailedStatusProcessor;

/**
 * Factory for obtaining TxnStatusProcessor instances. No selection logic implemented.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class TxnStatusFactory {

    // ApplicationContext is injected via Lombok-generated constructor
    private final ApplicationContext applicationContext;

    /**
     * Return a TxnStatusProcessor for the given status. No logic implemented — returns null.
     *
     * @param txnStatusId the status to get a processor for
     * @return a TxnStatusProcessor or null
     */
    public TxnStatusProcessor getStatusProcessor(int txnStatusId) {
        log.info("TxnStatusFactory.getStatusProcessor called with "
        		+ "txnStatusId={}", txnStatusId);

        switch (txnStatusId) {
            case 1:// Created
                return applicationContext.getBean(CreatedStatusProcessor.class);
            case 2:// Initiated
                return applicationContext.getBean(InitiatedStatusProcessor.class);
            case 3:// Pending
                return applicationContext.getBean(PendingStatusProcessor.class);
            case 4:// Approved
                return applicationContext.getBean(ApprovedStatusProcessor.class);
            case 5:// Success
                return applicationContext.getBean(SuccessStatusProcessor.class);
            case 6:// Failed
                return applicationContext.getBean(FailedStatusProcessor.class);
            default:
                log.warn("No processor found for status='{}'. Returning null.", txnStatusId);
                throw new RuntimeException("No processor found for status: " + txnStatusId);
        }
    }

}
