package com.unitrack.exception;

import org.springframework.http.HttpStatus;

/** Expected business-rule failure (validation, duplicate, not found). Carries the HTTP status. */
public class BusinessException extends RuntimeException {
    private final HttpStatus status;

    public BusinessException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
