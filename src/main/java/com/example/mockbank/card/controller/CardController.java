package com.example.mockbank.card.controller;

import com.example.mockbank.card.dto.CardRequest;
import com.example.mockbank.card.dto.CardResponse;
import com.example.mockbank.card.service.CardService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cards")
public class CardController {

    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CardResponse createCard(@Valid @RequestBody CardRequest request) {
        return cardService.createCard(request);
    }

    @GetMapping("/{id}")
    public CardResponse getCard(@PathVariable UUID id) {
        return cardService.getCard(id);
    }

    @PostMapping("/{id}/block")
    public CardResponse block(@PathVariable UUID id) {
        return cardService.block(id);
    }

    @PostMapping("/{id}/unblock")
    public CardResponse unblock(@PathVariable UUID id) {
        return cardService.unblock(id);
    }
}
