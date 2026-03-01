-- Enable UUID generation
create extension if not exists "pgcrypto";

create table if not exists users (
    id uuid primary key default gen_random_uuid(),

    firebase_uid varchar(255) not null unique,
    email varchar(255) not null unique,

    role varchar(50) not null,
    status varchar(50) not null,

    name varchar(255),
    photo_url varchar(1024),

    created_at timestamp with time zone not null default now(),
    updated_at timestamp with time zone not null default now(),

    -- Security constraints
    constraint users_role_check
        check (role in ('GENERAL', 'ADMIN')),

    constraint users_status_check
        check (status in ('ACTIVE', 'BLOCKED'))
);

-- Index for faster lookup by firebase UID
create index if not exists idx_users_firebase_uid
    on users(firebase_uid);

-- Index for email lookups
create index if not exists idx_users_email
    on users(email);
