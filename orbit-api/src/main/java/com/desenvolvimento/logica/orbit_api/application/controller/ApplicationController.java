package com.desenvolvimento.logica.orbit_api.application.controller;

import com.desenvolvimento.logica.orbit_api.application.dto.ApplicationResponse;
import com.desenvolvimento.logica.orbit_api.application.service.ApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
@Tag(name = "Sistemas", description = "Sistemas")
public class ApplicationController {

    private final ApplicationService service;

    public ApplicationController(ApplicationService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Obter sistemas", description = "Retorna todos os sistemas ativos")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Sistemas cadastrados",
                    content = @Content(schema = @Schema(implementation = ApplicationResponse.class))
            )
    })
    List<ApplicationResponse> findAll() {
        return service.findAllActives();
    }
}
