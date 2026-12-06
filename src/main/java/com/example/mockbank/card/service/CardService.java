package com.example.mockbank.card.service;

import com.example.mockbank.card.dto.CardRequest;
import com.example.mockbank.card.dto.CardResponse;
import com.example.mockbank.card.entity.Card;
import com.example.mockbank.card.repository.CardRepository;
import com.example.mockbank.common.exception.ApiException;
import java.time.YearMonth;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CardService {

    private final CardRepository cardRepository;
    private final PasswordEncoder passwordEncoder;

    public CardService(CardRepository cardRepository, PasswordEncoder passwordEncoder) {
        this.cardRepository = cardRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public CardResponse createCard(CardRequest request) {
        if (YearMonth.of(request.expiryYear(), request.expiryMonth()).isBefore(YearMonth.now())) {
            throw ApiException.unprocessable("INVALID_EXPIRY", "The expiry date is in the past");
        }
        if (cardRepository.existsByCardNumber(request.cardNumber())) {
            throw ApiException.conflict("CARD_ALREADY_EXISTS", "A card with this number already exists");
        }
          Card card = new Card(
                 request.cardNumber(),
                 request.cardholderName().trim(),
                 request.expiryMonth(),
                 request.expiryYear(),
                 passwordEncoder.encode(request.cvv())
        );

         return CardResponse.from(cardRepository.save(card));
    }

    @Transactional(readOnly = true)
    public CardResponse getCard(UUID id) {
        Card card = cardRepository.findById(id).orElseThrow(() -> ApiException.notFound("Card not found"));
        return CardResponse.from(card);
    }

    @Transactional
    public CardResponse block(UUID id) {
        Card card = cardRepository.findByIdForUpdate(id).orElseThrow(() -> ApiException.notFound("Card not found"));
        card.block();
        return CardResponse.from(card);
    }

    @Transactional
    public CardResponse unblock(UUID id) {
        Card card = cardRepository.findByIdForUpdate(id).orElseThrow(() -> ApiException.notFound("Card not found"));
        card.unblock();
        return CardResponse.from(card);
    }
}
