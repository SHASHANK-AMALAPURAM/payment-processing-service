package com.hulkhiretech.payments.service.impl.processor;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.dto.TransactionDTO;
import com.hulkhiretech.payments.entity.TransactionEntity;
import com.hulkhiretech.payments.repository.interfaces.TransactionRepository;
import com.hulkhiretech.payments.repository.interfaces.TransactionLogRepository;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class InitiatedStatusProcessor extends AbstractTxnStatusProcessor {

    public InitiatedStatusProcessor(ModelMapper modelMapper,
            TransactionRepository transactionRepository,
            TransactionLogRepository transactionLogRepository) {
        super(modelMapper, transactionRepository, transactionLogRepository);
    }
	
    @Override
    public TransactionDTO processInternal(TransactionDTO transactionDTO) {
        log.info("InitiatedStatusProcessor.processStatus called "
                + "transactionDTO: {}", transactionDTO);
        
        TransactionEntity entity = modelMapper.map(transactionDTO, TransactionEntity.class);
        log.info("Converted TransactionEntity: {}", entity);
        
        boolean isUpdated = transactionRepository.updateTransactionDetailsById(entity);
        log.info("Transaction updated in repository: {}", isUpdated);
        
        if (!isUpdated) {
			log.error("Failed to update transaction with ID: {}", entity.getId());
			throw new RuntimeException("Failed to update transaction with ID: " + entity.getId());
		} 
        
        log.info("Transaction updated successfully with ID: {}", entity.getId());
        return transactionDTO;
    }

}
