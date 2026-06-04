package com.voicecx;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class LateFeeWaiverIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void eligibleCardCanApplyWaiver() throws Exception {
        mockMvc.perform(get("/v1/cx-tools/customers/cust-001/cards/card-001/late-fee-waiver/eligibility"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eligible").value(true))
                .andExpect(jsonPath("$.lateFeeAmountCents").value(3500));

        mockMvc.perform(post("/v1/cx-tools/customers/cust-001/cards/card-001/late-fee-waiver")
                        .header("Idempotency-Key", "test-key-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {
                                  "confirmLastFour": "4242",
                                  "agentSessionId": "test-session"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applied").value(true))
                .andExpect(jsonPath("$.creditedAmountCents").value(3500));
    }

    @Test
    void cardWithPriorWaiverIsIneligible() throws Exception {
        mockMvc.perform(get("/v1/cx-tools/customers/cust-001/cards/card-002/late-fee-waiver/eligibility"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eligible").value(false))
                .andExpect(jsonPath("$.reasonCode").value("WAIVER_ALREADY_USED"));
    }
}
