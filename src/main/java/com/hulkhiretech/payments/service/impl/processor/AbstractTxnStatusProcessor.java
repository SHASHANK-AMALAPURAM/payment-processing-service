package com.hulkhiretech.payments.service.impl.processor;

import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;

import com.hulkhiretech.payments.constant.ErrorCodeEnum;
import com.hulkhiretech.payments.constant.TransactionStatusEnum;
import com.hulkhiretech.payments.dto.TransactionDTO;
import com.hulkhiretech.payments.entity.TransactionEntity;
import com.hulkhiretech.payments.entity.TransactionLogEntity;
import com.hulkhiretech.payments.exception.PaymentProcessingException;
import com.hulkhiretech.payments.repository.interfaces.TransactionLogRepository;
import com.hulkhiretech.payments.repository.interfaces.TransactionRepository;
import com.hulkhiretech.payments.service.interfaces.TxnStatusProcessor;

import lombok.extern.slf4j.Slf4j;

/**
 * Abstract base implementation of {@link TxnStatusProcessor}.
 *
 * This class provides a no-op/default implementation of {@link #processStatus}
 * that simply logs the invocation and returns the passed {@link TransactionDTO}.
 * Concrete processors may extend this class and override behavior as needed.
 */
@Slf4j
public abstract class AbstractTxnStatusProcessor implements TxnStatusProcessor {

	protected ModelMapper modelMapper;

	protected TransactionRepository transactionRepository;
	
	private TransactionLogRepository transactionLogRepository;

	public AbstractTxnStatusProcessor(ModelMapper modelMapper, 
			TransactionRepository transactionRepository,
			TransactionLogRepository transactionLogRepository) {
		this.modelMapper = modelMapper;
		this.transactionRepository = transactionRepository;
		this.transactionLogRepository = transactionLogRepository;
	}

	@Override
	public final TransactionDTO processStatus(TransactionDTO transactionDTO) {
		log.info("invoked with transactionDTO={}", transactionDTO);

		TransactionEntity oldEntity = transactionRepository.getTransactionByTxnReference(
				transactionDTO.getTxnReference());
		log.info("Fetched existing TransactionEntity: {}", oldEntity);

		// STEP1 - Handle duplicate status update:
		duplicateTxnCheck(transactionDTO, oldEntity);
		
		// STEP2 - if final status, dont process
		finalStatusCheck(transactionDTO, oldEntity);

		// STEP3 - call processInternal to do status specific processing
		TransactionDTO txnDto = processInternal(transactionDTO);

		// STEP4 - insert into TxnLog
		logTxnStatus(oldEntity, txnDto);
		
		// STEP5 for success/failed status, raise event to Kafka - TODO
		sendKafaEventForFinalStatus(txnDto);
		
		log.info("completed processing with result={}", txnDto);

		return txnDto;
	}

	private void sendKafaEventForFinalStatus(TransactionDTO txnDto) {
		if (txnDto.getTxnStatusId() == TransactionStatusEnum.SUCCESS.getId() 
				|| txnDto.getTxnStatusId() == TransactionStatusEnum.FAILED.getId()) {
			// raise event to Kafka - TODO
			log.info("Raising event to Kafka for transaction reference {} with status ID {}", 
					txnDto.getTxnReference(), txnDto.getTxnStatusId());
			
		}
	}

	private void logTxnStatus(TransactionEntity oldEntity, TransactionDTO txnDto) {
		String oldStatus = oldEntity != null 
				? TransactionStatusEnum.getById(oldEntity.getTxnStatusId()).getName() 
				: "N/A";
		
		TransactionLogEntity txnLog = TransactionLogEntity.builder()
				.transactionId(txnDto.getId())
				.txnFromStatus(oldStatus)
				
				.txnToStatus(
						TransactionStatusEnum.getById(
								txnDto.getTxnStatusId()).getName())
				.build();
		transactionLogRepository.logStatusChange(txnLog);
	}

	private void finalStatusCheck(TransactionDTO transactionDTO, TransactionEntity oldEntity) {
		if (oldEntity != null
				&& (oldEntity.getTxnStatusId() == TransactionStatusEnum.SUCCESS.getId() 
				|| oldEntity.getTxnStatusId() == TransactionStatusEnum.FAILED.getId())) {
			log.error("Transaction with reference {} already has final status ID {}. No further processing allowed.", 
					transactionDTO.getTxnReference(), oldEntity.getTxnStatusId());
			
			throw new PaymentProcessingException(
					ErrorCodeEnum.FINAL_STATUS_UPDATE_NOT_ALLOWED.getErrorCode(),
					ErrorCodeEnum.FINAL_STATUS_UPDATE_NOT_ALLOWED.getErrorMessage(),
					HttpStatus.INTERNAL_SERVER_ERROR
					);
		}
	}

	private void duplicateTxnCheck(TransactionDTO transactionDTO, TransactionEntity oldEntity) {
		if (oldEntity != null 
				&& oldEntity.getTxnStatusId() == transactionDTO.getTxnStatusId()) {
			log.error("Transaction with reference {} already has status ID {}. No processing needed.", 
					transactionDTO.getTxnReference(), transactionDTO.getTxnStatusId());
			
			throw new PaymentProcessingException(
					ErrorCodeEnum.DUPLICATE_STATUS_UPDATE.getErrorCode(),
					ErrorCodeEnum.DUPLICATE_STATUS_UPDATE.getErrorMessage(),
					HttpStatus.INTERNAL_SERVER_ERROR
					);
		}
	}

	/**
	 * Subclasses must implement this to provide status-specific processing.
	 *
	 * @param transactionDTO the transaction to process
	 * @return the processed transaction DTO
	 */
	public abstract TransactionDTO processInternal(TransactionDTO transactionDTO);

}
