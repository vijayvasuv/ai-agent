package com.voicecx.service;

import com.voicecx.api.ConflictException;
import com.voicecx.api.ResourceNotFoundException;
import com.voicecx.api.dto.ApplyWaiverRequest;
import com.voicecx.api.dto.WaiverAppliedResponse;
import com.voicecx.api.dto.WaiverEligibilityResponse;
import com.voicecx.domain.Card;
import com.voicecx.domain.CardStatus;
import com.voicecx.domain.LateFee;
import com.voicecx.domain.WaiverReasonCode;
import com.voicecx.domain.WaiverRecord;
import com.voicecx.repository.CardRepository;
import com.voicecx.repository.LateFeeRepository;
import com.voicecx.repository.WaiverRecordRepository;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LateFeeWaiverService {

    private static final Logger log = LoggerFactory.getLogger(LateFeeWaiverService.class);

    private final CustomerService customerService;
    private final CardRepository cardRepository;
    private final LateFeeRepository lateFeeRepository;
    private final WaiverRecordRepository waiverRecordRepository;

    public LateFeeWaiverService(
            CustomerService customerService,
            CardRepository cardRepository,
            LateFeeRepository lateFeeRepository,
            WaiverRecordRepository waiverRecordRepository) {
        this.customerService = customerService;
        this.cardRepository = cardRepository;
        this.lateFeeRepository = lateFeeRepository;
        this.waiverRecordRepository = waiverRecordRepository;
    }

    public WaiverEligibilityResponse checkEligibility(String customerId, String cardId) {
        customerId = customerService.resolveCustomerId(customerId);
        Card card = resolveCard(customerId, cardId);

        if (waiverRecordRepository.existsByCustomerIdAndCardId(customerId, cardId)) {
            var prior = waiverRecordRepository.findByCustomerIdAndCardId(customerId, cardId).orElseThrow();
            String date = DateTimeFormatter.ISO_LOCAL_DATE.format(
                    prior.getAppliedAt().atZone(ZoneOffset.UTC));
            return new WaiverEligibilityResponse(
                    false,
                    WaiverReasonCode.WAIVER_ALREADY_USED.name(),
                    "A late fee waiver was already applied to this card on " + date + ".",
                    null,
                    card.getLastFour());
        }

        if (card.getStatus() != CardStatus.ACTIVE) {
            return new WaiverEligibilityResponse(
                    false,
                    WaiverReasonCode.CARD_NOT_ACTIVE.name(),
                    "This card is not active, so a late fee waiver cannot be applied.",
                    null,
                    card.getLastFour());
        }

        LateFee fee = lateFeeRepository
                .findFirstByCardIdAndWaivedFalseOrderByBillingCycleDesc(cardId)
                .orElse(null);

        if (fee == null) {
            return new WaiverEligibilityResponse(
                    false,
                    WaiverReasonCode.NO_LATE_FEE.name(),
                    "There is no outstanding late fee on this card for the current billing cycle.",
                    null,
                    card.getLastFour());
        }

        return new WaiverEligibilityResponse(
                true,
                WaiverReasonCode.ELIGIBLE.name(),
                "Customer is eligible for a one-time late fee waiver.",
                fee.getAmountCents(),
                card.getLastFour());
    }

    @Transactional
    public WaiverAppliedResponse applyWaiver(
            String customerId,
            String cardId,
            ApplyWaiverRequest request,
            String idempotencyKey,
            String correlationId) {

        customerId = customerService.resolveCustomerId(customerId);
        var existingByKey = waiverRecordRepository.findByIdempotencyKey(idempotencyKey);
        if (existingByKey.isPresent()) {
            WaiverRecord record = existingByKey.get();
            Card card = resolveCard(customerId, cardId);
            log.info(
                    "Idempotent waiver replay customerId={} cardId={} correlationId={}",
                    customerId,
                    cardId,
                    correlationId);
            return toAppliedResponse(record, card.getLastFour(), true);
        }

        WaiverEligibilityResponse eligibility = checkEligibility(customerId, cardId);
        if (!eligibility.eligible()) {
            throw new ConflictException(eligibility.message());
        }

        Card card = resolveCard(customerId, cardId);
        if (!card.getLastFour().equals(request.confirmLastFour())) {
            throw new ConflictException("Card last-four confirmation does not match.");
        }

        LateFee fee = lateFeeRepository
                .findFirstByCardIdAndWaivedFalseOrderByBillingCycleDesc(cardId)
                .orElseThrow(() -> new ConflictException("No late fee available to waive."));

        fee.setWaived(true);
        lateFeeRepository.save(fee);

        WaiverRecord record = new WaiverRecord(
                UUID.randomUUID().toString(),
                customerId,
                cardId,
                fee.getAmountCents(),
                Instant.now(),
                idempotencyKey,
                request.agentSessionId(),
                correlationId);
        waiverRecordRepository.save(record);

        log.info(
                "Late fee waiver applied waiverId={} customerId={} cardId={} amountCents={} correlationId={}",
                record.getId(),
                customerId,
                cardId,
                fee.getAmountCents(),
                correlationId);

        return toAppliedResponse(record, card.getLastFour(), false);
    }

    private WaiverAppliedResponse toAppliedResponse(WaiverRecord record, String lastFour, boolean replay) {
        String prefix = replay ? "Waiver was already applied" : "Late fee waiver applied successfully";
        return new WaiverAppliedResponse(
                true,
                record.getId(),
                prefix + ". A credit of "
                        + formatDollars(record.getCreditedAmountCents())
                        + " will post to the card ending in "
                        + lastFour
                        + " within 1 to 2 business days.",
                record.getCreditedAmountCents(),
                lastFour);
    }

    private Card resolveCard(String customerId, String cardId) {
        return cardRepository
                .findByIdAndCustomerId(cardId, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found for customer."));
    }

    private static String formatDollars(long cents) {
        return String.format("$%.2f", cents / 100.0);
    }
}
