create table app_user (
    id            uuid         primary key,
    subject       varchar(100) not null unique,
    username      varchar(150) not null unique,
    first_name    varchar(100) not null,
    last_name     varchar(100) not null,
    email         varchar(254) not null unique,
    admin         boolean      not null default false,
    active        boolean      not null default true,
    created_at    timestamptz  not null default now(),
    last_login_at timestamptz
);

create index idx_app_user_sub
    on app_user(subject);