package com.desenvolvimento.logica.orbit_api.application.controller;

import com.desenvolvimento.logica.orbit_api.application.dto.ApplicationRequest;
import com.desenvolvimento.logica.orbit_api.application.dto.ApplicationResponse;
import com.desenvolvimento.logica.orbit_api.application.dto.ApplicationStatusRequest;
import com.desenvolvimento.logica.orbit_api.application.dto.ApplicationUpdateRequest;
import com.desenvolvimento.logica.orbit_api.application.service.ApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/applications")
@Tag(name = "Sistemas", description = "Sistemas")
public class ApplicationController {

    private final ApplicationService service;

    public ApplicationController(ApplicationService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Obter sistemas")
    List<ApplicationResponse> findAll(@RequestParam(defaultValue = "false") boolean includeInactive) {
        return service.findAll(includeInactive);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Criar sistema",
            parameters = @Parameter(name = "X-CSRF-TOKEN", in = ParameterIn.HEADER, required = true))
    ApplicationResponse create(@Valid @RequestBody ApplicationRequest request) {
        return service.create(request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar sistema")
    ApplicationResponse findById(@PathVariable UUID id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar sistema", parameters = @Parameter(name = "X-CSRF-TOKEN", in = ParameterIn.HEADER, required = true))
    ApplicationResponse update(@PathVariable UUID id,
                               @Valid @RequestBody ApplicationUpdateRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Ativar ou desativar sistema", parameters = @Parameter(name = "X-CSRF-TOKEN", in = ParameterIn.HEADER, required = true))
    ApplicationResponse changeStatus(@PathVariable UUID id,
                                     @Valid @RequestBody ApplicationStatusRequest request) {
        return service.changeStatus(id, request.active());
    }
}
