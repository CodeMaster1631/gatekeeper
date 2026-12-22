package com.gatekeeper.apimanagementservice.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.Map;

@AllArgsConstructor
@Getter
@Setter
public class ErrorResponse {

    private HttpStatus status;
    private String message;
    private Map<String, String> errors;
    private LocalDateTime timestamp;

}
