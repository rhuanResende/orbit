package com.desenvolvimento.logica.orbit_api.audit.service;

import com.desenvolvimento.logica.orbit_api.audit.model.Audit;
import com.desenvolvimento.logica.orbit_api.audit.repository.AuditRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Map;

@Service
public class AuditService {

    private final AuditRepository repository;

    public AuditService(AuditRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void record(String action, String entityType, Object entityId, Map<String, ?> details) {
        record(SecurityContextHolder.getContext().getAuthentication(),
                action, entityType, entityId, details);
    }

    @Transactional
    public void record(Authentication authentication, String action, String entityType,
                       Object entityId, Map<String, ?> details) {
        String subject = null;
        String username = null;
        if (authentication != null && authentication.getPrincipal() instanceof OidcUser user) {
            subject = user.getSubject();
            username = user.getPreferredUsername();
        }

        repository.save(new Audit(subject, username, action, entityType,
                entityId == null ? null : entityId.toString(), details, currentIp()));
    }

    private String currentIp() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            HttpServletRequest request = attributes.getRequest();
            return request.getRemoteAddr();
        }
        return null;
    }
}
