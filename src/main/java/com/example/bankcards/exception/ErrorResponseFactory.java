package com.example.bankcards.exception;

import org.springframework.http.HttpStatus;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
public class ErrorResponseFactory {

    public ErrorResponse create(HttpStatus status,
                                String error,
                                String message,
                                String path) {
        return create(status, error, message, List.of(), path);
    }

    public ErrorResponse create(HttpStatus status,
                                String error,
                                String message,
                                @Nullable List<String> details,
                                String path) {
        List<String> safeDetails = (details == null || details.isEmpty()) ? List.of() : List.copyOf(details);
        return new ErrorResponse(Instant.now(), status.value(), error, message, path, safeDetails);
    }
}
