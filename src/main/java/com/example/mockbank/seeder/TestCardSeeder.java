
package com.example.mockbank.seeder;

import com.example.mockbank.card.entity.Card;
import com.example.mockbank.card.repository.CardRepository;
import java.math.BigDecimal;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(
        prefix = "mockbank",
        name = "seed-test-cards",
        havingValue = "true"
)
public class TestCardSeeder implements CommandLineRunner {

    private static final Logger log =
            LoggerFactory.getLogger(TestCardSeeder.class);

    private final CardRepository cardRepository;
    private final PasswordEncoder passwordEncoder;

    public TestCardSeeder(
            CardRepository cardRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.cardRepository = cardRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {

        seedCard(
                "4000000000000002",
                "Demo Visa",
                "123",
                new BigDecimal("5000.00")
        );

        seedCard(
                "5555555555554444",
                "Demo Mastercard",
                "456",
                new BigDecimal("3000.00")
        );
    }

    private void seedCard(
            String cardNumber,
            String cardholderName,
            String cvv,
            BigDecimal initialBalance
    ) {

        if (cardRepository.existsByCardNumber(cardNumber)) {
            log.info("Demo card already exists: {}", cardNumber);
            return;
        }

        Card card = new Card(
                cardNumber,
                cardholderName,
                12,
                2030,
                passwordEncoder.encode(cvv)
        );

        card.credit(initialBalance);

        Card savedCard = cardRepository.save(card);

        log.info(
                "Created demo card: {} | ID: {} | Balance: {} EGP",
                cardNumber,
                savedCard.getId(),
                savedCard.getBalance()
        );
    }
}
