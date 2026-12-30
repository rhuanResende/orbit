package com.desenvolvimento.logica.orbit_api.auth.dto;

public record CsrfResponse(
        String headerName,
        String parameterName,
        String token
) {
}
