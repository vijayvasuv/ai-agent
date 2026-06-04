package com.voicecx.repository;

import com.voicecx.domain.LateFee;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LateFeeRepository extends JpaRepository<LateFee, String> {

    Optional<LateFee> findFirstByCardIdAndWaivedFalseOrderByBillingCycleDesc(String cardId);
}
