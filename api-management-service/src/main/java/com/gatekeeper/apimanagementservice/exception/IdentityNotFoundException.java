package com.gatekeeper.apimanagementservice.exception;

import org.springframework.http.HttpStatus;

public class IdentityNotFoundException extends RuntimeException {
    private HttpStatus status;

    public IdentityNotFoundException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public void setStatus(HttpStatus status) {
        this.status = status;
    }

}
