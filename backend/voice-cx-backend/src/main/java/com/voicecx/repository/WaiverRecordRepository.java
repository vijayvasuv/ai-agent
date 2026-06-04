package com.voicecx.repository;

import com.voicecx.domain.WaiverRecord;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WaiverRecordRepository extends JpaRepository<WaiverRecord, String> {

    boolean existsByCustomerIdAndCardId(String customerId, String cardId);

    Optional<WaiverRecord> findByCustomerIdAndCardId(String customerId, String cardId);

    Optional<WaiverRecord> findByIdempotencyKey(String idempotencyKey);
}
