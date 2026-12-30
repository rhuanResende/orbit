package com.desenvolvimento.logica.orbit_api.auth.dto;

public record AuthSessionResponse(
        boolean authenticated,
        UserProfile user
) {
}
