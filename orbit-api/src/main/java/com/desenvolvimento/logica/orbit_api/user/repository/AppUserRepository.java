package com.desenvolvimento.logica.orbit_api.user.repository;

import com.desenvolvimento.logica.orbit_api.user.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AppUserRepository extends JpaRepository<AppUser, UUID> {
    Optional<AppUser> findBySubject(String subject);
    boolean existsByAdminTrue();
}
