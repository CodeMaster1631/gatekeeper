package com.gatekeeper.apimanagementservice.exception;

import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpStatus;

@Getter
@Setter
public class IdentityNotFoundException extends RuntimeException {

    private HttpStatus status;

    public IdentityNotFoundException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

}
