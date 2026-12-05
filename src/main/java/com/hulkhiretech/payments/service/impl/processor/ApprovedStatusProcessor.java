package com.hulkhiretech.payments.service.impl.processor;

import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

import com.hulkhiretech.payments.constant.ErrorCodeEnum;
import com.hulkhiretech.payments.dto.TransactionDTO;
import com.hulkhiretech.payments.entity.TransactionEntity;
import com.hulkhiretech.payments.exception.PaymentProcessingException;
import com.hulkhiretech.payments.repository.interfaces.TransactionRepository;
import com.hulkhiretech.payments.repository.interfaces.TransactionLogRepository;

@Service
@Slf4j
public class ApprovedStatusProcessor extends AbstractTxnStatusProcessor {

	public ApprovedStatusProcessor(ModelMapper modelMapper,
			TransactionRepository transactionRepository,
			TransactionLogRepository transactionLogRepository) {
		super(modelMapper, transactionRepository, transactionLogRepository);
	}
	
    @Override
    public TransactionDTO processInternal(TransactionDTO transactionDTO) {
		log.info("ApprovedStatusProcessor.processStatus called "
				+ "transactionDTO: {}", transactionDTO);

		TransactionEntity entity = modelMapper.map(transactionDTO, TransactionEntity.class);
		log.info("Converted TransactionEntity: {}", entity);

		boolean isUpdated = transactionRepository.updateTransactionDetailsById(entity);
		log.info("Transaction updated in repository: {}", isUpdated);

		if (!isUpdated) {
			log.error("Failed to update transaction with ID: {}", entity.getId());
			throw new PaymentProcessingException(
					ErrorCodeEnum.TRANSACTION_UPDATE_FAILED.getErrorCode(),
					ErrorCodeEnum.TRANSACTION_UPDATE_FAILED.getErrorMessage(),
					HttpStatus.INTERNAL_SERVER_ERROR
					);
		} 

		log.info("Transaction updated successfully with ID: {}", entity.getId());
		return transactionDTO;
        
    }

}
