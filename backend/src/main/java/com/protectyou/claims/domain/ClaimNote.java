package com.protectyou.claims.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "claim_notes")
public class ClaimNote {

    @Id
    private String id;
    private String claimId;
    private String authorId;
    private String body;
    private Instant createdAt;

    protected ClaimNote() {
    }

    public ClaimNote(String id, String claimId, String authorId, String body, Instant createdAt) {
        this.id = id;
        this.claimId = claimId;
        this.authorId = authorId;
        this.body = body;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public String getClaimId() {
        return claimId;
    }

    public String getAuthorId() {
        return authorId;
    }

    public String getBody() {
        return body;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
