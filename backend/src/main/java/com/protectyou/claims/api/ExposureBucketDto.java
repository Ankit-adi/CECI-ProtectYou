package com.protectyou.claims.api;

import com.protectyou.claims.domain.MarketCode;

public record ExposureBucketDto(MarketCode market, String currency, String outstandingReserve, int openClaimCount) {
}
