package com.demo.api.domain.user.dto.response;

public record LoginResponse(
        String token,
        String email,
        String name
) {}
