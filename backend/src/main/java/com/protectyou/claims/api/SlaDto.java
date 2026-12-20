package com.protectyou.claims.api;

import java.time.Instant;

public record SlaDto(Instant dueAt, boolean breached, boolean paused, Instant pausedAt, int ageHours) {
}
