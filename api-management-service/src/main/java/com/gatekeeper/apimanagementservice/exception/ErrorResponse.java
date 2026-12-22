package com.gatekeeper.apimanagementservice.exception;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.Map;

@AllArgsConstructor
public class ErrorResponse {

    private HttpStatus status;
    private String message;
    private Map<String, String> errors;
    private LocalDateTime timestamp;

}
