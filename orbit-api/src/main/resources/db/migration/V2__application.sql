create table application (
    id UUID primary key,
    code varchar(50) not null unique,
    name varchar(100) not null,
    active boolean not null default true
);

create unique index uk_application_code
    on application(code)
    where code is not null;

create index idx_application_code
    on application(code);