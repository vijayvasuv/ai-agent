package com.voicecx.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "waiver_records")
public class WaiverRecord {

    @Id
    private String id;

    @Column(nullable = false)
    private String customerId;

    @Column(nullable = false)
    private String cardId;

    @Column(nullable = false)
    private long creditedAmountCents;

    @Column(nullable = false)
    private Instant appliedAt;

    @Column(unique = true, nullable = false)
    private String idempotencyKey;

    private String agentSessionId;

    private String correlationId;

    protected WaiverRecord() {
    }

    public WaiverRecord(
            String id,
            String customerId,
            String cardId,
            long creditedAmountCents,
            Instant appliedAt,
            String idempotencyKey,
            String agentSessionId,
            String correlationId) {
        this.id = id;
        this.customerId = customerId;
        this.cardId = cardId;
        this.creditedAmountCents = creditedAmountCents;
        this.appliedAt = appliedAt;
        this.idempotencyKey = idempotencyKey;
        this.agentSessionId = agentSessionId;
        this.correlationId = correlationId;
    }

    public String getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getCardId() {
        return cardId;
    }

    public long getCreditedAmountCents() {
        return creditedAmountCents;
    }

    public Instant getAppliedAt() {
        return appliedAt;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }
}
