package com.protectyou.claims.service;

import com.protectyou.claims.domain.ClaimStatus;
import com.protectyou.claims.domain.LineOfBusiness;
import com.protectyou.claims.domain.MarketCode;
import com.protectyou.claims.domain.Priority;

public record ClaimQuery(
        MarketCode market,
        LineOfBusiness lineOfBusiness,
        ClaimStatus status,
        Priority priority,
        Boolean slaBreached,
        String assigneeId,
        String q,
        String sort
) {
}
