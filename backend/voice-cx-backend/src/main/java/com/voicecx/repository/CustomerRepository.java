package com.voicecx.repository;

import com.voicecx.domain.Customer;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, String> {

    Optional<Customer> findByPhoneE164(String phoneE164);
}
