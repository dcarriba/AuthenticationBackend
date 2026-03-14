package com.project.softwarearchi.dto.authentication;

import com.project.softwarearchi.model.Group;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response returned after registration")
public record RegisterResponse(
	@Schema(example = "User registered. Verification email sent to user1@example.com") String message,
	IdentityResponse identity,
	@Schema(example = "USER") Group group,
	@Schema(example = "false") boolean verified
) {
}
