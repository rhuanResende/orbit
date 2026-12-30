create table audit_log (
    id             UUID primary key,
    occurred_at    timestamptz  not null default now(),
    actor_subject  varchar(100),
    actor_username varchar(150),
    action         varchar(60)  not null,
    entity_type    varchar(60),
    entity_id      varchar(100),
    details        jsonb,
    ip_address     varchar(45)
);

create index idx_audit_log_occurred_at
    on audit_log (occurred_at);

create index idx_audit_log_entity
    on audit_log (entity_type, entity_id);