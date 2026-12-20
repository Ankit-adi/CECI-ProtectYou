package com.protectyou.claims.controller;

import com.protectyou.claims.api.ExposureSummaryDto;
import com.protectyou.claims.domain.LineOfBusiness;
import com.protectyou.claims.domain.MarketCode;
import com.protectyou.claims.service.AdjusterService;
import com.protectyou.claims.service.ClaimService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class ExposureController {

    private final ClaimService claimService;
    private final AdjusterService adjusterService;

    public ExposureController(ClaimService claimService, AdjusterService adjusterService) {
        this.claimService = claimService;
        this.adjusterService = adjusterService;
    }

    @GetMapping("/exposure/summary")
    public ExposureSummaryDto summary(
            @RequestHeader("X-Adjuster-Id") String adjusterId,
            @RequestParam(required = false) MarketCode market,
            @RequestParam(required = false) LineOfBusiness lineOfBusiness,
            @RequestParam(required = false) String assigneeId
    ) {
        adjusterService.requireAdjuster(adjusterId);
        return claimService.exposure(adjusterId, market, lineOfBusiness, assigneeId);
    }
}
