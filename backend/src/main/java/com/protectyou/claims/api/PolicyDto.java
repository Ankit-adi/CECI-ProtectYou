package com.protectyou.claims.api;

import com.protectyou.claims.domain.LineOfBusiness;
import com.protectyou.claims.domain.MarketCode;

public record PolicyDto(
        String id,
        String policyNumber,
        MarketCode market,
        LineOfBusiness lineOfBusiness,
        String claimantId,
        String currency
) {
}
