package com.example.mockbank.card.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record CardRequest(
        @NotBlank @Pattern(regexp = "\\d{16}", message = "must be exactly 16 digits")
        String cardNumber,

        @NotBlank @Size(max = 100)
        String cardholderName,

        @NotNull @Min(1) @Max(12)
        Integer expiryMonth,

        @NotNull @Min(2000) @Max(2100)
        Integer expiryYear,

        @NotBlank @Pattern(regexp = "\\d{3}", message = "must be exactly 3 digits")
        String cvv
) {
}
