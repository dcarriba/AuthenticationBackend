package com.project.softwarearchi.dto.admin;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response returned when a user is deleted")
public record DeleteUserResponse(
        @Schema(example = "User deleted successfully") String message
) {
}
