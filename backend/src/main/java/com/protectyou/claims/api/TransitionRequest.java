package com.protectyou.claims.api;

import com.protectyou.claims.domain.ClaimStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TransitionRequest(
        @NotNull ClaimStatus toStatus,
        @Size(max = 500) String reason
) {
}
