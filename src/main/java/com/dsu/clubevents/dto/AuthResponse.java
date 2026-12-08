package com.dsu.clubevents.dto;

public record AuthResponse(
        Long id,
        String username,
        String role,
        String token
) {
}