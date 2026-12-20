package com.protectyou.claims.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "claim_messages")
public class ClaimMessage {

    @Id
    private String id;
    private String claimId;
    private String authorId;

    @Enumerated(EnumType.STRING)
    private MessageAuthorRole authorRole;

    private String body;
    private Instant createdAt;

    protected ClaimMessage() {
    }

    public ClaimMessage(String id, String claimId, String authorId, MessageAuthorRole authorRole,
                        String body, Instant createdAt) {
        this.id = id;
        this.claimId = claimId;
        this.authorId = authorId;
        this.authorRole = authorRole;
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

    public MessageAuthorRole getAuthorRole() {
        return authorRole;
    }

    public String getBody() {
        return body;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
