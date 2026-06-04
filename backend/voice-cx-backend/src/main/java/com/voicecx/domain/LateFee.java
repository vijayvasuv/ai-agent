package com.voicecx.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "late_fees")
public class LateFee {

    @Id
    private String id;

    @Column(nullable = false)
    private String cardId;

    @Column(nullable = false)
    private long amountCents;

    @Column(nullable = false)
    private String billingCycle;

    @Column(nullable = false)
    private boolean waived;

    protected LateFee() {
    }

    public LateFee(String id, String cardId, long amountCents, String billingCycle, boolean waived) {
        this.id = id;
        this.cardId = cardId;
        this.amountCents = amountCents;
        this.billingCycle = billingCycle;
        this.waived = waived;
    }

    public String getId() {
        return id;
    }

    public String getCardId() {
        return cardId;
    }

    public long getAmountCents() {
        return amountCents;
    }

    public String getBillingCycle() {
        return billingCycle;
    }

    public boolean isWaived() {
        return waived;
    }

    public void setWaived(boolean waived) {
        this.waived = waived;
    }
}
