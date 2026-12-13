package com.example.mockbank.transaction.service;

import com.example.mockbank.card.repository.CardRepository;
import com.example.mockbank.common.dto.PageResponse;
import com.example.mockbank.common.exception.ApiException;
import com.example.mockbank.transaction.dto.TransactionResponse;
import com.example.mockbank.transaction.repository.TransactionRepository;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionService {

    private static final int MAX_PAGE_SIZE = 100;

    private final TransactionRepository transactionRepository;
    private final CardRepository cardRepository;

    public TransactionService(TransactionRepository transactionRepository, CardRepository cardRepository) {
        this.transactionRepository = transactionRepository;
        this.cardRepository = cardRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<TransactionResponse> history(UUID cardId, int page, int size) {
        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
            throw ApiException.badRequest("INVALID_PAGE",
                    "page must be 0 or more and size between 1 and " + MAX_PAGE_SIZE);
        }
        if (!cardRepository.existsById(cardId)) {
            throw ApiException.notFound("Card not found");
        }
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return PageResponse.from(transactionRepository.findByCard_Id(cardId, pageRequest).map(TransactionResponse::from));
    }

    @Transactional(readOnly = true)
    public TransactionResponse get(UUID id) {
        return transactionRepository.findById(id)
                .map(TransactionResponse::from)
                .orElseThrow(() -> ApiException.notFound("Transaction not found"));
    }
}
