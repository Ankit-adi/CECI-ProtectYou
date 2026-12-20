package com.protectyou.claims.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "repairers")
public class Repairer {

    @Id
    private String id;
    private String name;

    @Enumerated(EnumType.STRING)
    private MarketCode market;

    protected Repairer() {
    }

    public Repairer(String id, String name, MarketCode market) {
        this.id = id;
        this.name = name;
        this.market = market;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public MarketCode getMarket() {
        return market;
    }
}
