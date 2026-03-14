package com.project.softwarearchi.dto.authentication;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Response returned after successful login")
public record LoginResponse(
        @Schema(example = "Authentication successful") String message,
        @Schema(example = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ1c2VyMSJ9.signature") String token,
        @Schema(example = "2026-03-15T14:30:00") LocalDateTime expiresAt
) {
}
