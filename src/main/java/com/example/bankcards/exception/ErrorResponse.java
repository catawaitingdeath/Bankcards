package com.example.bankcards.exception;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

@Schema(name = "ErrorResponse", description = "Standardized error payload returned by the API")
public record ErrorResponse(
        @Schema(description = "Timestamp when the error was generated (UTC)",
                example = "2025-09-19T18:55:00.628Z") Instant timestamp,
        @Schema(description = "HTTP status code that represents the error", example = "401") int status,
        @Schema(description = "Short error identifier", example = "Unauthorized") String error,
        @Schema(description = "Human readable description of the problem",
                example = "Authentication failed") String message,
        @Schema(description = "Request path that triggered the error", example = "/api/cards") String path,
        @ArraySchema(schema = @Schema(example = "field: validation issue"),
                arraySchema = @Schema(description = "Detailed error messages")) List<String> details) {
}
