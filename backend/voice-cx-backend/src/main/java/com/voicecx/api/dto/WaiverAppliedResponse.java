package com.voicecx.api.dto;

public record WaiverAppliedResponse(
        boolean applied,
        String waiverId,
        String message,
        long creditedAmountCents,
        String cardLastFour) {
}
