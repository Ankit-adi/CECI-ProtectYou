package com.protectyou.claims.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "claim_events")
public class ClaimEvent {

    @Id
    private String id;
    private String claimId;

    @Enumerated(EnumType.STRING)
    private EventType type;

    private String actorId;
    private String summary;
    private Instant createdAt;

    protected ClaimEvent() {
    }

    public ClaimEvent(String id, String claimId, EventType type, String actorId, String summary, Instant createdAt) {
        this.id = id;
        this.claimId = claimId;
        this.type = type;
        this.actorId = actorId;
        this.summary = summary;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public String getClaimId() {
        return claimId;
    }

    public EventType getType() {
        return type;
    }

    public String getActorId() {
        return actorId;
    }

    public String getSummary() {
        return summary;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
