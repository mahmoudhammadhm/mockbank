package com.example.mockbank.card.dto;

import com.example.mockbank.card.entity.Card;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record CardResponse(
        UUID id,
        String maskedCardNumber,
        String cardholderName,
        int expiryMonth,
        int expiryYear,
        BigDecimal balance,
        String currency,
        String status,
        Instant createdAt
) {

    public static CardResponse from(Card card) {
        String number = card.getCardNumber();
        String masked = "**** **** **** " + number.substring(number.length() - 4);
        return new CardResponse(card.getId(), masked, card.getCardholderName(), card.getExpiryMonth(),
                card.getExpiryYear(), card.getBalance(), card.getCurrency(), card.getStatus().name(),
                card.getCreatedAt());
    }
}
