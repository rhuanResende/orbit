package com.desenvolvimento.logica.orbit_api.audit.model;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "audit_log")
@Immutable
public class Audit {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "occurred_at", nullable = false, insertable = false, updatable = false)
    private Instant occurredAt;

    @Column(name = "actor_subject", length = 100)
    private String actorSubject;

    @Column(name = "actor_username", length = 150)
    private String actorUsername;

    @Column(length = 60, nullable = false)
    private String action;

    @Column(name = "entity_type", length = 60)
    private String entityType;

    @Column(name = "entity_id", length = 100)
    private String entityId;

    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, ?> details;

    @Column(name = "ip_address", length = 45)
    private String ip;

    protected Audit() {
    }

    public Audit(String actorSubject, String actorUsername, String action, String entityType, String entityId, Map<String, ?> details, String ip) {
        this.actorSubject = actorSubject;
        this.actorUsername = actorUsername;
        this.action = action;
        this.entityType = entityType;
        this.entityId = entityId;
        this.details = details;
        this.ip = ip;
    }

    public UUID getId() {
        return id;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public String getActorSubject() {
        return actorSubject;
    }

    public String getActorUsername() {
        return actorUsername;
    }

    public String getAction() {
        return action;
    }

    public String getEntityType() {
        return entityType;
    }

    public String getEntityId() {
        return entityId;
    }

    public Map<String, ?> getDetails() {
        return details;
    }

    public String getIp() {
        return ip;
    }
}
