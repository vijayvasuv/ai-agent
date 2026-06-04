package com.voicecx.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "cards")
public class Card {

    @Id
    private String id;

    @Column(nullable = false)
    private String customerId;

    @Column(nullable = false, length = 4)
    private String lastFour;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CardStatus status;

    private String productName;

    protected Card() {
    }

    public Card(String id, String customerId, String lastFour, CardStatus status, String productName) {
        this.id = id;
        this.customerId = customerId;
        this.lastFour = lastFour;
        this.status = status;
        this.productName = productName;
    }

    public String getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getLastFour() {
        return lastFour;
    }

    public CardStatus getStatus() {
        return status;
    }

    public String getProductName() {
        return productName;
    }
}
