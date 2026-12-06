package com.example.mockbank.transaction.controller;

import com.example.mockbank.common.dto.PageResponse;
import com.example.mockbank.transaction.dto.TransactionResponse;
import com.example.mockbank.transaction.service.TransactionService;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping("/cards/{cardId}/transactions")
    public PageResponse<TransactionResponse> history(@PathVariable UUID cardId,
                                                     @RequestParam(defaultValue = "0") int page,
                                                     @RequestParam(defaultValue = "20") int size) {
        return transactionService.history(cardId, page, size);
    }

    @GetMapping("/transactions/{id}")
    public TransactionResponse get(@PathVariable UUID id) {
        return transactionService.get(id);
    }
}
