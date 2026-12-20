package com.protectyou.claims.api;

import com.protectyou.claims.domain.EventType;
import java.time.Instant;

public record ClaimEventDto(String id, String claimId, EventType type, String actorId, String summary, Instant createdAt) {
}
