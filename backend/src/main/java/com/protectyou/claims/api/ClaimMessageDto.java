package com.protectyou.claims.api;

import com.protectyou.claims.domain.MessageAuthorRole;
import java.time.Instant;

public record ClaimMessageDto(
        String id,
        String claimId,
        String authorId,
        MessageAuthorRole authorRole,
        String body,
        Instant createdAt
) {
}
