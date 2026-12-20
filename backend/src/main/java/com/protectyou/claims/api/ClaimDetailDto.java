package com.protectyou.claims.api;

import com.protectyou.claims.domain.ClaimStatus;
import com.protectyou.claims.domain.LineOfBusiness;
import com.protectyou.claims.domain.MarketCode;
import com.protectyou.claims.domain.Priority;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record ClaimDetailDto(
        String id,
        String claimNumber,
        MarketCode market,
        LineOfBusiness lineOfBusiness,
        ClaimStatus status,
        Priority priority,
        String claimantName,
        String assigneeId,
        MoneyDto reserve,
        SlaDto sla,
        int version,
        Instant updatedAt,
        ClaimantDto claimant,
        PolicyDto policy,
        LocalDate incidentDate,
        String description,
        String location,
        String vehicleRegistration,
        String propertyReference,
        RepairerDto repairer,
        List<ClaimStatus> allowedTransitions,
        Instant createdAt
) {
}
