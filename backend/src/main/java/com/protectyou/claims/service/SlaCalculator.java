package com.protectyou.claims.service;

import com.protectyou.claims.api.SlaDto;
import com.protectyou.claims.domain.Claim;
import com.protectyou.claims.domain.ClaimStatus;
import java.time.Duration;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class SlaCalculator {

    private final int slaHours;

    public SlaCalculator(@Value("${protectyou.sla-hours:72}") int slaHours) {
        this.slaHours = slaHours;
    }

    public SlaDto calculate(Claim claim, Instant now) {
        boolean paused = claim.getStatus() == ClaimStatus.ADDITIONAL_INFO_REQUIRED;
        long pausedSeconds = claim.getSlaPausedSeconds();
        if (paused && claim.getSlaPausedAt() != null) {
            pausedSeconds += Math.max(0, Duration.between(claim.getSlaPausedAt(), now).getSeconds());
        }
        Instant dueAt = claim.getCreatedAt().plus(Duration.ofHours(slaHours)).plusSeconds(pausedSeconds);
        long ageSeconds = Math.max(0, Duration.between(claim.getCreatedAt(), now).getSeconds() - pausedSeconds);
        boolean breached = !paused && now.isAfter(dueAt);
        return new SlaDto(dueAt, breached, paused, claim.getSlaPausedAt(), (int) (ageSeconds / 3600));
    }
}
