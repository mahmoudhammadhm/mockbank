package com.example.mockbank.transaction.entity;

import com.example.mockbank.card.entity.Card;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "transactions", uniqueConstraints = {
        @UniqueConstraint(name = "uk_transactions_idempotency_key", columnNames = "idempotency_key")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "card_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_transactions_card"))
    private Card card;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, updatable = false)
    private TransactionType type;

    @Column(nullable = false, precision = 19, scale = 2, updatable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10, updatable = false)
    private TransactionStatus status;

    @Column(name = "reason_code", length = 40, updatable = false)
    private String reasonCode;

    @Column(length = 255, updatable = false)
    private String description;

    @Column(name = "balance_before", nullable = false, precision = 19, scale = 2, updatable = false)
    private BigDecimal balanceBefore;

    @Column(name = "balance_after", nullable = false, precision = 19, scale = 2, updatable = false)
    private BigDecimal balanceAfter;

    @Column(name = "idempotency_key", length = 100, updatable = false)
    private String idempotencyKey;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    private Transaction(Card card, TransactionType type, BigDecimal amount, TransactionStatus status,
                        String reasonCode, String description, BigDecimal balanceBefore,
                        BigDecimal balanceAfter, String idempotencyKey) {
        this.card = card;
        this.type = type;
        this.amount = amount;
        this.status = status;
        this.reasonCode = reasonCode;
        this.description = description;
        this.balanceBefore = balanceBefore;
        this.balanceAfter = balanceAfter;
        this.idempotencyKey = idempotencyKey;
        this.createdAt = Instant.now();
    }

    public UUID getCardId() {
        return card.getId();
    }

    public static Transaction success(Card card, TransactionType type, BigDecimal amount, String description,
                                      BigDecimal balanceBefore, BigDecimal balanceAfter, String idempotencyKey) {
        return new Transaction(card, type, amount, TransactionStatus.SUCCESS, null, description,
                balanceBefore, balanceAfter, idempotencyKey);
    }

    public static Transaction failed(Card card, TransactionType type, BigDecimal amount, String reasonCode,
                                     String description, BigDecimal balance, String idempotencyKey) {
        return new Transaction(card, type, amount, TransactionStatus.FAILED, reasonCode, description,
                balance, balance, idempotencyKey);
    }
}
