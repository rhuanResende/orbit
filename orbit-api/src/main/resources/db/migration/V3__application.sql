create table application (
    id UUID primary key,
    code varchar(50) not null,
    name varchar(100) not null,
    active boolean not null default true
);

create index idx_application_code
    on application(code);