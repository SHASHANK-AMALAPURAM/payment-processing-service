package com.hulkhiretech.payments.repository.impl;

import java.sql.Types;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.hulkhiretech.payments.entity.TransactionLogEntity;
import com.hulkhiretech.payments.repository.interfaces.TransactionLogRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Repository
@RequiredArgsConstructor
public class TransactionLogRepositoryImpl implements TransactionLogRepository {

    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    @Override
    public boolean logStatusChange(TransactionLogEntity transactionLogEntity) {

        log.info("Logging transaction status change: {}", transactionLogEntity);

        String sql = """
                INSERT INTO Transaction_Log
                (
                    transactionId,
                    txnFromStatus,
                    txnToStatus
                )
                VALUES
                (
                    :transactionId,
                    :txnFromStatus,
                    :txnToStatus
                )
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("transactionId", transactionLogEntity.getTransactionId(), Types.INTEGER)
                .addValue("txnFromStatus", transactionLogEntity.getTxnFromStatus(), Types.VARCHAR)
                .addValue("txnToStatus", transactionLogEntity.getTxnToStatus(), Types.VARCHAR);

        int rowsAffected = namedParameterJdbcTemplate.update(sql, params);

        log.info("Transaction log inserted. rowsAffected={}", rowsAffected);

        return rowsAffected > 0;
    }
}