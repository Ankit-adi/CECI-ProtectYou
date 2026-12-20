package com.protectyou.claims.service;

import com.protectyou.claims.domain.Adjuster;
import com.protectyou.claims.error.ApiException;
import com.protectyou.claims.error.ErrorCode;
import com.protectyou.claims.repository.AdjusterRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class AdjusterService {

    private final AdjusterRepository adjusterRepository;

    public AdjusterService(AdjusterRepository adjusterRepository) {
        this.adjusterRepository = adjusterRepository;
    }

    public Adjuster requireAdjuster(String adjusterId) {
        if (adjusterId == null || adjusterId.isBlank()) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, ErrorCode.MISSING_ADJUSTER,
                    "X-Adjuster-Id header is required");
        }
        return adjusterRepository.findById(adjusterId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, ErrorCode.UNKNOWN_ADJUSTER,
                        "Unknown adjuster: " + adjusterId));
    }
}
