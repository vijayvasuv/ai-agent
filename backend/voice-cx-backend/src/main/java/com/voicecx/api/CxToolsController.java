package com.voicecx.api;

import com.voicecx.api.dto.ApplyWaiverRequest;
import com.voicecx.api.dto.CardsResponse;
import com.voicecx.api.dto.CustomerResponse;
import com.voicecx.api.dto.WaiverAppliedResponse;
import com.voicecx.api.dto.WaiverEligibilityResponse;
import com.voicecx.service.CustomerService;
import com.voicecx.service.LateFeeWaiverService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/cx-tools")
public class CxToolsController {

    private final CustomerService customerService;
    private final LateFeeWaiverService lateFeeWaiverService;

    public CxToolsController(CustomerService customerService, LateFeeWaiverService lateFeeWaiverService) {
        this.customerService = customerService;
        this.lateFeeWaiverService = lateFeeWaiverService;
    }

    @GetMapping("/customers")
    public CustomerResponse getCustomerByPhone(@RequestParam String phone) {
        return customerService.findByPhone(phone);
    }

    @GetMapping("/customers/{customerId}/cards")
    public CardsResponse getCards(@PathVariable String customerId) {
        return customerService.listCards(customerId);
    }

    @GetMapping("/customers/{customerId}/cards/{cardId}/late-fee-waiver/eligibility")
    public WaiverEligibilityResponse checkEligibility(
            @PathVariable String customerId,
            @PathVariable String cardId,
            @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId) {
        return lateFeeWaiverService.checkEligibility(customerId, cardId);
    }

    @PostMapping("/customers/{customerId}/cards/{cardId}/late-fee-waiver")
    public WaiverAppliedResponse applyWaiver(
            @PathVariable String customerId,
            @PathVariable String cardId,
            @Valid @RequestBody ApplyWaiverRequest request,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId) {
        return lateFeeWaiverService.applyWaiver(customerId, cardId, request, idempotencyKey, correlationId);
    }
}
