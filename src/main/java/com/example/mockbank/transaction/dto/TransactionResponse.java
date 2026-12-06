package com.example.mockbank.transaction.dto;

import com.example.mockbank.transaction.entity.Transaction;
import com.example.mockbank.transaction.entity.TransactionStatus;
import com.example.mockbank.transaction.entity.TransactionType;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionResponse(
        UUID id,
        UUID cardId,
        TransactionType type,
        BigDecimal amount,
        TransactionStatus status,
        String reasonCode,
        String description,
        BigDecimal balanceAfter,
        Instant createdAt
) {

    public static TransactionResponse from(Transaction tx) {
        return new TransactionResponse(tx.getId(), tx.getCardId(), tx.getType(), tx.getAmount(), tx.getStatus(),
                tx.getReasonCode(), tx.getDescription(), tx.getBalanceAfter(), tx.getCreatedAt());
    }
}
