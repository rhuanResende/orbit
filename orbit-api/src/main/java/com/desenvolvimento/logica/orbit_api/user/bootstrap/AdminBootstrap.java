package com.desenvolvimento.logica.orbit_api.user.bootstrap;

import com.desenvolvimento.logica.orbit_api.audit.service.AuditService;
import com.desenvolvimento.logica.orbit_api.shared.Action;
import com.desenvolvimento.logica.orbit_api.shared.EntityType;
import com.desenvolvimento.logica.orbit_api.user.keycloak.KeycloakAdminClient;
import com.desenvolvimento.logica.orbit_api.user.model.AppUser;
import com.desenvolvimento.logica.orbit_api.user.repository.AppUserRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Map;

@Component
public class AdminBootstrap implements ApplicationRunner {

    private final AppUserRepository repository;
    private final KeycloakAdminClient keycloak;
    private final AuditService auditService;
    private final String username;
    private final String email;
    private final String password;
    private final String firstName;
    private final String lastName;

    public AdminBootstrap(
            AppUserRepository repository,
            KeycloakAdminClient keycloak,
            AuditService auditService,
            @Value("${orbit.admin.username}") String username,
            @Value("${orbit.admin.email}") String email,
            @Value("${orbit.admin.password}") String password,
            @Value("${orbit.admin.firstname}") String firstName,
            @Value("${orbit.admin.lastname}") String lastName) {
        this.repository = repository;
        this.keycloak = keycloak;
        this.auditService = auditService;
        this.username = username.toLowerCase(Locale.ROOT);
        this.email = email;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    @Override
    @Transactional
    public void run(@NonNull ApplicationArguments args) throws Exception {
        if (repository.existsByAdminTrue()) {
            return;
        }
        var subject = keycloak.findUserId(username).orElseGet(() -> {
            if (username.isBlank()) {
                throw new IllegalStateException("Defina ORBIT_ADMIN_USERNAME no .env");
            }
            if (email.isBlank()) {
                throw new IllegalStateException("Defina ORBIT_ADMIN_EMAIL no .env");
            }
            if (password.isBlank()) {
                throw new IllegalStateException("Defina ORBIT_ADMIN_PASSWORD no .env");
            }
            return keycloak.createUser(username, email, firstName, lastName, password);
        });
        var admin = repository.save(new AppUser(
                subject,
                username,
                firstName,
                lastName,
                email,
                true
        ));
        auditService.record(
                Action.ADMIN_BOOTSTRAPPED.name(),
                EntityType.APP_USER.name(),
                admin.getId(),
                Map.of("username", username)
        );
    }
}
