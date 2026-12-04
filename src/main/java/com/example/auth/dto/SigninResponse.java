package com.example.auth.dto;

import java.time.Instant;

/** Step 8: response returned to the client (no password!). */
public record SigninResponse(Long id, String username, Instant createdAt, String message) {}
