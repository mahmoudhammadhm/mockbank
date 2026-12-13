package com.example.mockbank.payment.dto;

import java.time.Instant;
import java.util.UUID;

public record PaymentOtpResponse(UUID challengeId, Instant expiresAt, String message) {
}
