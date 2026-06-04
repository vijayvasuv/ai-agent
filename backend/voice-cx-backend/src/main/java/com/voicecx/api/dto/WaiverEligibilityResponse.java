package com.voicecx.api.dto;

public record WaiverEligibilityResponse(
        boolean eligible,
        String reasonCode,
        String message,
        Long lateFeeAmountCents,
        String cardLastFour) {
}
