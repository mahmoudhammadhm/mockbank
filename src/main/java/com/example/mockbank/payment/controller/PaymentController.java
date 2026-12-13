package com.example.mockbank.payment.controller;

import com.example.mockbank.payment.dto.ConfirmPaymentRequest;
import com.example.mockbank.payment.dto.PaymentOtpRequest;
import com.example.mockbank.payment.dto.PaymentOtpResponse;
import com.example.mockbank.payment.service.PaymentService;
import com.example.mockbank.transaction.dto.TransactionResponse;
import com.example.mockbank.transaction.entity.TransactionStatus;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/otp")
    public PaymentOtpResponse requestOtp(
            @Valid @RequestBody PaymentOtpRequest request,
            @RequestHeader("Idempotency-Key") String idempotencyKey) {
        validateIdempotencyKey(idempotencyKey);
        return paymentService.requestOtp(request, idempotencyKey);
    }

    @PostMapping("/confirm")
    public ResponseEntity<TransactionResponse> confirm(
            @Valid @RequestBody ConfirmPaymentRequest request) {
        TransactionResponse response = paymentService.confirmPayment(request.challengeId(), request.otp());
        if (response.status() == TransactionStatus.FAILED) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(response);
        }
        return ResponseEntity.ok(response);
    }

    private void validateIdempotencyKey(String key) {
        if (key == null || key.isBlank() || key.length() > 100) {
            throw new com.example.mockbank.common.exception.ApiException(
                    400, "INVALID_IDEMPOTENCY_KEY", "Idempotency-Key must contain 1 to 100 characters");
        }
    }
}
