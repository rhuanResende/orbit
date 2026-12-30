package com.desenvolvimento.logica.orbit_api.application.dto;

import com.desenvolvimento.logica.orbit_api.application.model.Application;

import java.util.UUID;

public record ApplicationResponse(
        UUID id,
        String code,
        String name,
        boolean active
) {

    public static ApplicationResponse from(Application application) {
        return new ApplicationResponse(
                application.getId(),
                application.getCode(),
                application.getName(),
                application.isActive()
        );
    }
}
