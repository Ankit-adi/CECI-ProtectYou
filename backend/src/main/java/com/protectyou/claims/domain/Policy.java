package com.protectyou.claims.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "policies")
public class Policy {

    @Id
    private String id;
    private String policyNumber;

    @Enumerated(EnumType.STRING)
    private MarketCode market;

    @Enumerated(EnumType.STRING)
    private LineOfBusiness lineOfBusiness;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "claimant_id")
    private Claimant claimant;

    private String currency;

    protected Policy() {
    }

    public Policy(String id, String policyNumber, MarketCode market, LineOfBusiness lineOfBusiness,
                  Claimant claimant, String currency) {
        this.id = id;
        this.policyNumber = policyNumber;
        this.market = market;
        this.lineOfBusiness = lineOfBusiness;
        this.claimant = claimant;
        this.currency = currency;
    }

    public String getId() {
        return id;
    }

    public String getPolicyNumber() {
        return policyNumber;
    }

    public MarketCode getMarket() {
        return market;
    }

    public LineOfBusiness getLineOfBusiness() {
        return lineOfBusiness;
    }

    public Claimant getClaimant() {
        return claimant;
    }

    public String getCurrency() {
        return currency;
    }
}
