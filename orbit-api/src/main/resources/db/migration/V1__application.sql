create table application (
    id UUID primary key,
    code varchar(50) not null unique,
    name varchar(100) not null,
    active boolean not null default true
)