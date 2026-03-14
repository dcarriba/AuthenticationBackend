package com.project.softwarearchi.controller.authentication;

import java.time.LocalDateTime;

public record LoginResponse(String message, String token, LocalDateTime expiresAt) {}
