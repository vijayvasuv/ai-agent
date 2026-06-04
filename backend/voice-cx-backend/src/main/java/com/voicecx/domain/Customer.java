package com.voicecx.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "customers")
public class Customer {

    @Id
    private String id;

    @Column(nullable = false)
    private String displayName;

    @Column(unique = true, nullable = false)
    private String phoneE164;

    private String externalRef;

    protected Customer() {
    }

    public Customer(String id, String displayName, String phoneE164, String externalRef) {
        this.id = id;
        this.displayName = displayName;
        this.phoneE164 = phoneE164;
        this.externalRef = externalRef;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getPhoneE164() {
        return phoneE164;
    }

    public String getExternalRef() {
        return externalRef;
    }
}
