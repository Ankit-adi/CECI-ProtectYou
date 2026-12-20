package com.protectyou.claims.api;

import java.time.Instant;
import java.util.List;

public record ExposureSummaryDto(Instant generatedAt, List<ExposureBucketDto> buckets, int openClaimCount) {
}
