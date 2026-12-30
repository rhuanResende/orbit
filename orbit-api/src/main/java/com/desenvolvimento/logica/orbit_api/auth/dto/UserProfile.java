package com.desenvolvimento.logica.orbit_api.auth.dto;

public record UserProfile(
        String subject,
        String username,
        String email,
        String name
) {
}
