package com.protectyou.claims.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "claims")
public class Claim {

    @Id
    private String id;
    private String claimNumber;

    @Enumerated(EnumType.STRING)
    private MarketCode market;

    @Enumerated(EnumType.STRING)
    private LineOfBusiness lineOfBusiness;

    @Enumerated(EnumType.STRING)
    private ClaimStatus status;

    @Enumerated(EnumType.STRING)
    private Priority priority;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "policy_id")
    private Policy policy;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "claimant_id")
    private Claimant claimant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "repairer_id")
    private Repairer repairer;

    private String assigneeId;
    private LocalDate incidentDate;
    private String description;
    private String location;
    private String vehicleRegistration;
    private String propertyReference;

    @Column(precision = 12, scale = 2)
    private BigDecimal reserveAmount;
    private String currency;

    private Instant createdAt;
    private Instant updatedAt;
    private Instant slaPausedAt;
    private long slaPausedSeconds;

    @Version
    private Long version;

    protected Claim() {
    }

    public Claim(String id, String claimNumber, Policy policy, Claimant claimant, Repairer repairer,
                 String assigneeId, ClaimStatus status, Priority priority, LocalDate incidentDate,
                 String description, String location, String vehicleRegistration, String propertyReference,
                 BigDecimal reserveAmount, Instant createdAt) {
        this.id = id;
        this.claimNumber = claimNumber;
        this.policy = policy;
        this.claimant = claimant;
        this.repairer = repairer;
        this.assigneeId = assigneeId;
        this.market = policy.getMarket();
        this.lineOfBusiness = policy.getLineOfBusiness();
        this.status = status;
        this.priority = priority;
        this.incidentDate = incidentDate;
        this.description = description;
        this.location = location;
        this.vehicleRegistration = vehicleRegistration;
        this.propertyReference = propertyReference;
        this.reserveAmount = reserveAmount;
        this.currency = policy.getCurrency();
        this.createdAt = createdAt;
        this.updatedAt = createdAt;
        this.slaPausedSeconds = 0;
        if (status == ClaimStatus.ADDITIONAL_INFO_REQUIRED) {
            this.slaPausedAt = createdAt;
        }
    }

    public String getId() {
        return id;
    }

    public String getClaimNumber() {
        return claimNumber;
    }

    public MarketCode getMarket() {
        return market;
    }

    public LineOfBusiness getLineOfBusiness() {
        return lineOfBusiness;
    }

    public ClaimStatus getStatus() {
        return status;
    }

    public Priority getPriority() {
        return priority;
    }

    public Policy getPolicy() {
        return policy;
    }

    public Claimant getClaimant() {
        return claimant;
    }

    public Repairer getRepairer() {
        return repairer;
    }

    public String getAssigneeId() {
        return assigneeId;
    }

    public LocalDate getIncidentDate() {
        return incidentDate;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public String getVehicleRegistration() {
        return vehicleRegistration;
    }

    public String getPropertyReference() {
        return propertyReference;
    }

    public BigDecimal getReserveAmount() {
        return reserveAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Instant getSlaPausedAt() {
        return slaPausedAt;
    }

    public long getSlaPausedSeconds() {
        return slaPausedSeconds;
    }

    public Long getVersion() {
        return version;
    }

    public void setAssigneeId(String assigneeId) {
        this.assigneeId = assigneeId;
    }

    public void setStatus(ClaimStatus status) {
        this.status = status;
    }

    public void setReserveAmount(BigDecimal reserveAmount) {
        this.reserveAmount = reserveAmount;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public void setSlaPausedAt(Instant slaPausedAt) {
        this.slaPausedAt = slaPausedAt;
    }

    public void addSlaPausedSeconds(long seconds) {
        this.slaPausedSeconds += seconds;
    }
}
