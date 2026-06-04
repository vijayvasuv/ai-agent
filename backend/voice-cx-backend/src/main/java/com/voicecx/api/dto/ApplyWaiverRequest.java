package com.voicecx.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ApplyWaiverRequest(
        @NotBlank @Size(min = 4, max = 4) String confirmLastFour,
        @NotBlank String agentSessionId,
        String reason) {
}
