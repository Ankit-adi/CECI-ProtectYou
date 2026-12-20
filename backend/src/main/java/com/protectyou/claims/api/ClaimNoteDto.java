package com.protectyou.claims.api;

import java.time.Instant;

public record ClaimNoteDto(String id, String claimId, String authorId, String body, Instant createdAt) {
}
