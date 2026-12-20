package com.protectyou.claims.api;

import com.protectyou.claims.domain.DocumentCategory;
import java.time.Instant;

public record ClaimDocumentDto(
        String id,
        String claimId,
        String fileName,
        String contentType,
        long sizeBytes,
        DocumentCategory category,
        String uploadedBy,
        Instant uploadedAt
) {
}
