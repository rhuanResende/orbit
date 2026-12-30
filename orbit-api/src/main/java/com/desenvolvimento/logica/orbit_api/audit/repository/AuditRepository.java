package com.desenvolvimento.logica.orbit_api.audit.repository;

import com.desenvolvimento.logica.orbit_api.audit.model.Audit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AuditRepository extends JpaRepository<Audit, UUID> {
}
