package com.desenvolvimento.logica.orbit_api.audit.listener;

import com.desenvolvimento.logica.orbit_api.audit.service.AuditService;
import com.desenvolvimento.logica.orbit_api.shared.Action;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.InteractiveAuthenticationSuccessEvent;
import org.springframework.security.authentication.event.LogoutSuccessEvent;
import org.springframework.stereotype.Component;

@Component
public class AuthenticationAuditListener {

    private final AuditService service;

    public AuthenticationAuditListener(AuditService service) {
        this.service = service;
    }

    @EventListener
    public void onLogin(InteractiveAuthenticationSuccessEvent event) {
        service.record(
                event.getAuthentication(),
                Action.LOGIN.name(),
                null,
                null,
                null
        );
    }

    @EventListener
    public void onLogout(LogoutSuccessEvent event) {
        service.record(
                event.getAuthentication(),
                Action.LOGOUT.name(),
                null,
                null,
                null
        );
    }
}
