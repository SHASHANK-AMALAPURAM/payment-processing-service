package com.hulkhiretech.payments.repository.interfaces;

import com.hulkhiretech.payments.entity.TransactionEntity;

/**
 * Repository interface for transaction persistence operations.
 * Method implementations intentionally left empty as requested.
 */
public interface TransactionRepository {

    /**
     * Persist the given transaction entity.
     * No implementation logic should be written here.
     *
     * @param transaction the transaction entity to save
     */
    void saveTransaction(TransactionEntity transaction);
    
    TransactionEntity getTransactionByTxnReference(String txnReference);
    
    boolean updateTransactionDetailsById(TransactionEntity transactionEntity);
}
