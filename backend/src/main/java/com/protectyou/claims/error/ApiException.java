package com.protectyou.claims.error;

import com.protectyou.claims.api.FieldErrorDto;
import java.util.List;
import org.springframework.http.HttpStatus;

public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final ErrorCode code;
    private final List<FieldErrorDto> details;
    private final Integer currentVersion;

    public ApiException(HttpStatus status, ErrorCode code, String message) {
        this(status, code, message, List.of(), null);
    }

    public ApiException(HttpStatus status, ErrorCode code, String message, List<FieldErrorDto> details,
                        Integer currentVersion) {
        super(message);
        this.status = status;
        this.code = code;
        this.details = details;
        this.currentVersion = currentVersion;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public ErrorCode getCode() {
        return code;
    }

    public List<FieldErrorDto> getDetails() {
        return details;
    }

    public Integer getCurrentVersion() {
        return currentVersion;
    }
}
