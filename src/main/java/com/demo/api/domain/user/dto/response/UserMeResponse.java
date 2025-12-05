package com.demo.api.domain.user.dto.response;

public record UserMeResponse(Long id, String email, String name, String role) {
}
