package com.desenvolvimento.logica.orbit_api.application.dto;

import jakarta.validation.constraints.NotNull;

public record ApplicationStatusRequest(
        @NotNull
        Boolean active
) {
}
