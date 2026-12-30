package com.desenvolvimento.logica.orbit_api.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ApplicationUpdateRequest(
        @NotBlank
        @Size(max = 100)
        String name
) {
}
