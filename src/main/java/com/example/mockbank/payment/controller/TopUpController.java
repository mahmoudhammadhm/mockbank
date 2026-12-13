package com.example.mockbank.payment.controller;

import com.example.mockbank.payment.dto.TopUpRequest;
import com.example.mockbank.payment.service.TopUpService;
import com.example.mockbank.transaction.dto.TransactionResponse;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cards/{cardId}/topups")
public class TopUpController {

    private final TopUpService topUpService;

    public TopUpController(TopUpService topUpService) {
        this.topUpService = topUpService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse topUp(
            @PathVariable UUID cardId,
            @Valid @RequestBody TopUpRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        if (idempotencyKey != null && (idempotencyKey.isBlank() || idempotencyKey.length() > 100)) {
            throw new com.example.mockbank.common.exception.ApiException(
                    400, "INVALID_IDEMPOTENCY_KEY", "Idempotency-Key must contain 1 to 100 characters");
        }
        return topUpService.topUp(cardId, request, idempotencyKey);
    }
}
