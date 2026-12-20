package com.protectyou.claims.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReserveUpdateRequest(
        @NotBlank String amount,
        @NotBlank @Size(max = 500) String reason
) {
}
