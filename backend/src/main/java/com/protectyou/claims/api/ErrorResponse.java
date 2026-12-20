package com.protectyou.claims.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.protectyou.claims.error.ErrorCode;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ErrorResponse(
        ErrorCode code,
        String message,
        List<FieldErrorDto> details,
        Integer currentVersion
) {
}
