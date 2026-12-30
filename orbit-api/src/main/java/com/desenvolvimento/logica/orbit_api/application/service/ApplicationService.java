package com.desenvolvimento.logica.orbit_api.application.service;

import com.desenvolvimento.logica.orbit_api.application.dto.ApplicationResponse;
import com.desenvolvimento.logica.orbit_api.application.model.Application;
import com.desenvolvimento.logica.orbit_api.application.repository.ApplicationRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ApplicationService {

    private final ApplicationRepository repository;

    public ApplicationService(ApplicationRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> findAllActives() {
        return repository
                .findAll(Sort.by("name"))
                .stream()
                .filter(Application::isActive)
                .map(ApplicationResponse::from)
                .toList();
    }
}
