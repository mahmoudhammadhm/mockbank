package com.example.mockbank.payment.service;

import com.example.mockbank.card.entity.Card;
import com.example.mockbank.card.repository.CardRepository;
import com.example.mockbank.common.exception.ApiException;
import com.example.mockbank.payment.dto.TopUpRequest;
import com.example.mockbank.transaction.dto.TransactionResponse;
import com.example.mockbank.transaction.entity.Transaction;
import com.example.mockbank.transaction.entity.TransactionType;
import com.example.mockbank.transaction.repository.TransactionRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TopUpService {

    private final CardRepository cardRepository;
    private final TransactionRepository transactionRepository;

    public TopUpService(CardRepository cardRepository, TransactionRepository transactionRepository) {
        this.cardRepository = cardRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public TransactionResponse topUp(UUID cardId, TopUpRequest request, String idempotencyKey) {
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            var previous = transactionRepository.findByIdempotencyKey(idempotencyKey);
            if (previous.isPresent()) {
                Transaction existing = previous.get();
                if (!existing.getCardId().equals(cardId)
                        || existing.getAmount().compareTo(request.amount()) != 0
                        || existing.getType() != TransactionType.TOPUP
                        || !java.util.Objects.equals(existing.getDescription(), request.description())) {
                    throw ApiException.conflict("IDEMPOTENCY_KEY_REUSED",
                            "The idempotency key was already used for a different request");
                }
                return TransactionResponse.from(existing);
            }
        }

        Card card = cardRepository.findByIdForUpdate(cardId)
                .orElseThrow(() -> ApiException.notFound("Card not found"));
        if (!card.isActive()) {
            throw ApiException.unprocessable("CARD_BLOCKED", "A blocked card cannot be topped up");
        }
        if (card.isExpired()) {
            throw ApiException.unprocessable("CARD_EXPIRED", "An expired card cannot be topped up");
        }

        var balanceBefore = card.getBalance();
        card.credit(request.amount());
        Transaction transaction = Transaction.success(card, TransactionType.TOPUP, request.amount(),
                request.description(), balanceBefore, card.getBalance(), idempotencyKey);
        return TransactionResponse.from(transactionRepository.save(transaction));
    }
}
