package com.voicecx.service;

import com.voicecx.api.ResourceNotFoundException;
import com.voicecx.api.dto.CardSummary;
import com.voicecx.api.dto.CardsResponse;
import com.voicecx.api.dto.CustomerResponse;
import com.voicecx.domain.Card;
import com.voicecx.domain.Customer;
import com.voicecx.repository.CardRepository;
import com.voicecx.repository.CustomerRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CardRepository cardRepository;

    public CustomerService(CustomerRepository customerRepository, CardRepository cardRepository) {
        this.customerRepository = customerRepository;
        this.cardRepository = cardRepository;
    }

    public CustomerResponse findByPhone(String phone) {
        String normalized = normalizePhoneE164(phone);
        Customer customer = customerRepository
                .findByPhoneE164(normalized)
                .orElseThrow(() -> new ResourceNotFoundException("No customer found for phone."));
        return new CustomerResponse(customer.getId(), customer.getDisplayName(), customer.getExternalRef());
    }

    public CardsResponse listCards(String customerId) {
        String resolvedId = resolveCustomerId(customerId);
        List<CardSummary> cards = cardRepository.findByCustomerId(resolvedId).stream()
                .map(this::toSummary)
                .toList();
        return new CardsResponse(cards);
    }

    private CardSummary toSummary(Card card) {
        return new CardSummary(
                card.getId(),
                card.getLastFour(),
                card.getStatus().name(),
                card.getProductName());
    }

    /**
     * Resolves internal customer id (cust-001). If the agent mistakenly passes a phone number as
     * customerId, looks up by phone.
     */
    public String resolveCustomerId(String customerIdOrPhone) {
        if (customerIdOrPhone == null || customerIdOrPhone.isBlank()) {
            throw new ResourceNotFoundException("Customer not found.");
        }
        if (customerRepository.existsById(customerIdOrPhone)) {
            return customerIdOrPhone;
        }
        if (looksLikePhone(customerIdOrPhone)) {
            return findByPhone(customerIdOrPhone).customerId();
        }
        throw new ResourceNotFoundException("Customer not found.");
    }

    private static boolean looksLikePhone(String value) {
        if (value.startsWith("+")) {
            return true;
        }
        String digits = value.replaceAll("\\D", "");
        return digits.length() >= 10;
    }

    /** Accepts E.164 (+15551234567) and common voice/STT variants (15551234567, 5551234567). */
    static String normalizePhoneE164(String phone) {
        if (phone == null || phone.isBlank()) {
            return phone;
        }
        String digits = phone.trim().replaceAll("[^0-9+]", "");
        if (digits.startsWith("+")) {
            return digits;
        }
        String numbersOnly = digits.replace("+", "");
        if (numbersOnly.length() == 10) {
            return "+1" + numbersOnly;
        }
        if (numbersOnly.length() == 11 && numbersOnly.startsWith("1")) {
            return "+" + numbersOnly;
        }
        return phone.trim();
    }
}
