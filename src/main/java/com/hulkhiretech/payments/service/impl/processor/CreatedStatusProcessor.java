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
public class CreatedStatusProcessor extends AbstractTxnStatusProcessor {
	
    public CreatedStatusProcessor(ModelMapper modelMapper,
            TransactionRepository transactionRepository,
            TransactionLogRepository transactionLogRepository) {
        super(modelMapper, transactionRepository, transactionLogRepository);
    }

    @Override
    public TransactionDTO processInternal(TransactionDTO transactionDTO) {
        log.info("CreatedStatusProcessor.processStatus called "
                + "transactionDTO: {}", transactionDTO);
        
        TransactionEntity entity = convertToEntity(transactionDTO);
        log.info("Converted TransactionEntity: {}", entity);
        
        transactionRepository.saveTransaction(entity);
        log.info("Transaction saved to repository");

        // print the PK id
        log.info("Saved TransactionEntity with ID: {}", entity.getId());
        
        transactionDTO.setId(entity.getId());
        
        return transactionDTO;
    }
    
    private TransactionEntity convertToEntity(TransactionDTO transactionDTO) {
        return modelMapper.map(transactionDTO, TransactionEntity.class);
    }

}
