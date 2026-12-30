package com.desenvolvimento.logica.orbit_api.application.service;

import com.desenvolvimento.logica.orbit_api.application.dto.ApplicationRequest;
import com.desenvolvimento.logica.orbit_api.application.dto.ApplicationResponse;
import com.desenvolvimento.logica.orbit_api.application.dto.ApplicationUpdateRequest;
import com.desenvolvimento.logica.orbit_api.application.model.Application;
import com.desenvolvimento.logica.orbit_api.application.repository.ApplicationRepository;
import com.desenvolvimento.logica.orbit_api.audit.service.AuditService;
import com.desenvolvimento.logica.orbit_api.shared.Action;
import com.desenvolvimento.logica.orbit_api.shared.EntityType;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class ApplicationService {

    private final ApplicationRepository repository;
    private final AuditService auditService;

    public ApplicationService(ApplicationRepository repository, AuditService auditService) {
        this.repository = repository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> findAll(boolean includeInactive) {
        var applications = includeInactive
                ? repository.findAll(Sort.by("name"))
                : repository.findByActiveTrueOrderByName();
        return applications
                .stream()
                .map(ApplicationResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ApplicationResponse findById(UUID id) {
        return ApplicationResponse.from(getOrThrow(id));
    }

    public ApplicationResponse create(ApplicationRequest request) {
        if (repository.existsByCode(request.code())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Já existe um sistema com esse código."
            );
        }
        Application application = new Application(
                request.code(),
                request.name().strip()
        );
        var saved = repository.save(application);
        auditService.record(
                Action.APPLICATION_CREATED.name(),
                EntityType.APPLICATION.name(),
                saved.getId(),
                Map.of("code", saved.getCode(), "name", saved.getName())
            );
        return ApplicationResponse.from(saved);
    }

    public ApplicationResponse update(UUID id, ApplicationUpdateRequest request) {
        var application = getOrThrow(id);
        var before = application.getName();
        var after = request.name().strip();
        if (!before.equals(after)) {
            application.setName(after);
            auditService.record(
                    Action.APPLICATION_UPDATED.name(),
                    EntityType.APPLICATION.name(),
                    id,
                    Map.of("name", Map.of("before", before, "after", after))
            );
        }
        return ApplicationResponse.from(application);
    }

    public ApplicationResponse changeStatus(UUID id, boolean active) {
        var application = getOrThrow(id);
        if (application.isActive() != active) {
            application.setActive(active);
            var action = active ? Action.APPLICATION_ACTIVATED.name() : Action.APPLICATION_DEACTIVATED.name();
            auditService.record(
                    action,
                    EntityType.APPLICATION.name(),
                    id,
                    Map.of("code", application.getCode())
            );
        }
        return ApplicationResponse.from(application);
    }

    private Application getOrThrow(UUID id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Sistema não encontrado"));
    }
}
