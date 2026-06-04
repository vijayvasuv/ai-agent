package com.voicecx.config;

import com.voicecx.domain.Card;
import com.voicecx.domain.CardStatus;
import com.voicecx.domain.Customer;
import com.voicecx.domain.LateFee;
import com.voicecx.domain.WaiverRecord;
import com.voicecx.repository.CardRepository;
import com.voicecx.repository.CustomerRepository;
import com.voicecx.repository.LateFeeRepository;
import com.voicecx.repository.WaiverRecordRepository;
import java.time.Instant;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DemoDataLoader {

    @Bean
    CommandLineRunner seedDemoData(
            CustomerRepository customers,
            CardRepository cards,
            LateFeeRepository lateFees,
            WaiverRecordRepository waivers) {
        return args -> {
            Customer alice = new Customer("cust-001", "Alice Johnson", "+15551234567", "EXT-1001");
            customers.save(alice);

            Card cardEligible = new Card("card-001", "cust-001", "4242", CardStatus.ACTIVE, "Rewards Platinum");
            Card cardUsed = new Card("card-002", "cust-001", "1111", CardStatus.ACTIVE, "Cash Back");
            cards.save(cardEligible);
            cards.save(cardUsed);

            lateFees.save(new LateFee("fee-001", "card-001", 3500, "2026-05", false));
            lateFees.save(new LateFee("fee-002", "card-002", 2900, "2026-04", true));

            waivers.save(new WaiverRecord(
                    "waiver-prior",
                    "cust-001",
                    "card-002",
                    2900,
                    Instant.parse("2025-11-02T14:00:00Z"),
                    "seed-waiver-card-002",
                    "seed-session",
                    "seed-correlation"));

            Customer bob = new Customer("cust-002", "Bob Smith", "+15559876543", "EXT-1002");
            customers.save(bob);
            cards.save(new Card("card-003", "cust-002", "9999", CardStatus.ACTIVE, "Standard"));
            lateFees.save(new LateFee("fee-003", "card-003", 2500, "2026-05", false));
        };
    }
}
