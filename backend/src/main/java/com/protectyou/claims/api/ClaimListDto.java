package com.protectyou.claims.api;

import java.util.List;

public record ClaimListDto(List<ClaimSummaryDto> items, int total) {
}
