package com.voicecx.api;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ApiInfoController {

    @GetMapping("/")
    public Map<String, Object> root() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("service", "voice-cx-backend");
        body.put("status", "UP");
        body.put("apiBase", "/v1/cx-tools");
        body.put("tryInBrowser", "/v1/cx-tools/customers?phone=%2B15551234567");
        body.put("h2Console", "/h2-console");
        return body;
    }

    @GetMapping("/v1/cx-tools")
    public Map<String, Object> apiIndex() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("version", "1.0.0");
        body.put("openapi", "See repo: openapi/cx-tools-api.yaml");
        body.put(
                "endpoints",
                List.of(
                        "GET  /customers?phone={e164}",
                        "GET  /customers/{customerId}/cards",
                        "GET  /customers/{customerId}/cards/{cardId}/late-fee-waiver/eligibility",
                        "POST /customers/{customerId}/cards/{cardId}/late-fee-waiver"));
        body.put(
                "demoPhones",
                List.of("+15551234567 (Alice, 2 cards)", "+15559876543 (Bob, 1 card)"));
        return body;
    }
}
