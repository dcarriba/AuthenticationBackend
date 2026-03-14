package com.project.softwarearchi.dto.common;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Standard message response")
public record MessageResponse(
        @Schema(example = "Operation completed successfully") String message
) {
}
