package com.example.mockbank.otp.repository;

import com.example.mockbank.otp.entity.PaymentOtpChallenge;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PaymentOtpChallengeRepository extends JpaRepository<PaymentOtpChallenge, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from PaymentOtpChallenge c where c.id = :id")
    Optional<PaymentOtpChallenge> findByIdForUpdate(@Param("id") UUID id);
}
