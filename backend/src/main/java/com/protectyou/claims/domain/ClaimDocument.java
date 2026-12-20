package com.protectyou.claims.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "claim_documents")
public class ClaimDocument {

    @Id
    private String id;
    private String claimId;
    private String fileName;
    private String contentType;
    private long sizeBytes;

    @Enumerated(EnumType.STRING)
    private DocumentCategory category;

    private String uploadedBy;
    private Instant uploadedAt;
    private String storagePath;

    protected ClaimDocument() {
    }

    public ClaimDocument(String id, String claimId, String fileName, String contentType, long sizeBytes,
                         DocumentCategory category, String uploadedBy, Instant uploadedAt, String storagePath) {
        this.id = id;
        this.claimId = claimId;
        this.fileName = fileName;
        this.contentType = contentType;
        this.sizeBytes = sizeBytes;
        this.category = category;
        this.uploadedBy = uploadedBy;
        this.uploadedAt = uploadedAt;
        this.storagePath = storagePath;
    }

    public String getId() {
        return id;
    }

    public String getClaimId() {
        return claimId;
    }

    public String getFileName() {
        return fileName;
    }

    public String getContentType() {
        return contentType;
    }

    public long getSizeBytes() {
        return sizeBytes;
    }

    public DocumentCategory getCategory() {
        return category;
    }

    public String getUploadedBy() {
        return uploadedBy;
    }

    public Instant getUploadedAt() {
        return uploadedAt;
    }

    public String getStoragePath() {
        return storagePath;
    }
}
