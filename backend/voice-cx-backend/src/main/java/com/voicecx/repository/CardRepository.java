package com.voicecx.repository;

import com.voicecx.domain.Card;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardRepository extends JpaRepository<Card, String> {

    List<Card> findByCustomerId(String customerId);

    Optional<Card> findByIdAndCustomerId(String id, String customerId);
}
