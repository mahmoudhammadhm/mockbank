package com.example.mockbank.payment.service;

import com.example.mockbank.card.entity.Card;
import com.example.mockbank.card.entity.CardStatus;
import com.example.mockbank.card.repository.CardRepository;
import com.example.mockbank.common.exception.ApiException;
import com.example.mockbank.otp.entity.PaymentOtpChallenge;
import com.example.mockbank.otp.repository.PaymentOtpChallengeRepository;
import com.example.mockbank.payment.dto.PaymentOtpRequest;
import com.example.mockbank.payment.dto.PaymentOtpResponse;
import com.example.mockbank.transaction.dto.TransactionResponse;
import com.example.mockbank.transaction.entity.Transaction;
import com.example.mockbank.transaction.entity.TransactionType;
import com.example.mockbank.transaction.repository.TransactionRepository;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);
    private static final int OTP_VALIDITY_MINUTES = 5;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final CardRepository cardRepository;
    private final TransactionRepository transactionRepository;
    private final PaymentOtpChallengeRepository challengeRepository;
    private final PasswordEncoder passwordEncoder;

    public PaymentService(CardRepository cardRepository,
                          TransactionRepository transactionRepository,
                          PaymentOtpChallengeRepository challengeRepository,
                          PasswordEncoder passwordEncoder) {
        this.cardRepository = cardRepository;
        this.transactionRepository = transactionRepository;
        this.challengeRepository = challengeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public PaymentOtpResponse requestOtp(PaymentOtpRequest request, String idempotencyKey) {
        Card card = cardRepository.findByCardNumber(request.cardNumber())
                .orElseThrow(() -> ApiException.unprocessable("INVALID_CARD_DETAILS", "Card details are invalid"));

        boolean expiryMatches = card.getExpiryMonth() == request.expiryMonth()
                && card.getExpiryYear() == request.expiryYear();
        boolean cvvMatches = passwordEncoder.matches(request.cvv(), card.getCvvHash());
        if (!expiryMatches || !cvvMatches) {
            throw ApiException.unprocessable("INVALID_CARD_DETAILS", "Card details are invalid");
        }
        if (card.getStatus() != CardStatus.ACTIVE) {
            throw ApiException.unprocessable("CARD_BLOCKED", "The card is not active");
        }
        if (card.isExpired()) {
            throw ApiException.unprocessable("CARD_EXPIRED", "The card has expired");
        }

        String otp = String.format("%06d", SECURE_RANDOM.nextInt(1_000_000));
        Instant expiresAt = Instant.now().plus(OTP_VALIDITY_MINUTES, ChronoUnit.MINUTES);
        PaymentOtpChallenge challenge = new PaymentOtpChallenge(card.getId(), request.amount(),
                request.description(), idempotencyKey, passwordEncoder.encode(otp), expiresAt);
        challenge = challengeRepository.save(challenge);

        // Demo delivery only. Replace this log with an SMS/email provider before production.
        log.info("DEMO OTP for payment challenge {}: {} (expires at {})", challenge.getId(), otp, expiresAt);
        return new PaymentOtpResponse(challenge.getId(), expiresAt,
                "Demo OTP generated. Check the application log to complete this test payment.");
    }

    @Transactional(noRollbackFor = ApiException.class)
    public TransactionResponse confirmPayment(UUID challengeId, String otp) {
        PaymentOtpChallenge challenge = challengeRepository.findByIdForUpdate(challengeId)
                .orElseThrow(() -> ApiException.notFound("Payment challenge not found"));

        var previous = transactionRepository.findByIdempotencyKey(challenge.getIdempotencyKey());
        if (previous.isPresent()) {
            Transaction existing = previous.get();
            if (!existing.getCardId().equals(challenge.getCardId())
                    || existing.getAmount().compareTo(challenge.getAmount()) != 0
                    || existing.getType() != TransactionType.PAYMENT
                    || !java.util.Objects.equals(existing.getDescription(), challenge.getDescription())) {
                throw ApiException.conflict("IDEMPOTENCY_KEY_REUSED",
                        "The idempotency key was already used for a different request");
            }
            return TransactionResponse.from(existing);
        }

        if (challenge.isUsed()) {
            throw ApiException.conflict("OTP_ALREADY_USED", "This payment challenge has already been used");
        }
        if (challenge.isExpired()) {
            challenge.markUsed();
            throw ApiException.unprocessable("OTP_EXPIRED", "The OTP has expired. Request a new one");
        }
        if (challenge.isLocked()) {
            challenge.markUsed();
            throw ApiException.unprocessable("OTP_ATTEMPTS_EXCEEDED", "Too many incorrect OTP attempts");
        }
        if (!passwordEncoder.matches(otp, challenge.getOtpHash())) {
            challenge.registerFailedAttempt();
            if (challenge.isLocked()) {
                challenge.markUsed();
            }
            throw ApiException.unprocessable("INVALID_OTP", "The OTP is invalid");
        }

        challenge.markUsed();
        Card card = cardRepository.findByIdForUpdate(challenge.getCardId())
                .orElseThrow(() -> ApiException.notFound("Card not found"));
        var balanceBefore = card.getBalance();

        if (!card.isActive()) {
            return TransactionResponse.from(transactionRepository.save(Transaction.failed(card,
                    TransactionType.PAYMENT, challenge.getAmount(), "CARD_BLOCKED",
                    challenge.getDescription(), balanceBefore, challenge.getIdempotencyKey())));
        }
        if (card.isExpired()) {
            return TransactionResponse.from(transactionRepository.save(Transaction.failed(card,
                    TransactionType.PAYMENT, challenge.getAmount(), "CARD_EXPIRED",
                    challenge.getDescription(), balanceBefore, challenge.getIdempotencyKey())));
        }
        if (balanceBefore.compareTo(challenge.getAmount()) < 0) {
            return TransactionResponse.from(transactionRepository.save(Transaction.failed(card,
                    TransactionType.PAYMENT, challenge.getAmount(), "INSUFFICIENT_FUNDS",
                    challenge.getDescription(), balanceBefore, challenge.getIdempotencyKey())));
        }

        card.debit(challenge.getAmount());
        Transaction transaction = Transaction.success(card, TransactionType.PAYMENT, challenge.getAmount(),
                challenge.getDescription(), balanceBefore, card.getBalance(), challenge.getIdempotencyKey());
        return TransactionResponse.from(transactionRepository.save(transaction));
    }
}
