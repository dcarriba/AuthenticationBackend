package com.project.softwarearchi.dto.common;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Standard error response")
public record ErrorResponse(
        @Schema(example = "Invalid username or password") String message
) {
}
