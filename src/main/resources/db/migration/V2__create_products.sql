-- Enable UUID generation (already enabled in V1 but good practice to ensure)
-- create extension if not exists "pgcrypto";

create table if not exists products (
    id uuid primary key default gen_random_uuid(),

    -- Core info
    name varchar(255) not null,
    slug varchar(255) not null unique,
    description text,

    -- Pricing
    price numeric(12,2) not null check (price >= 0),
    currency varchar(3) not null,

    -- Product classification
    type varchar(50) not null,        -- COURSE | DIGITAL | PHYSICAL
    status varchar(50) not null,      -- DRAFT | PUBLISHED | ARCHIVED

    -- Ecommerce flexibility
    sku varchar(100) unique,
    stock integer check (stock is null or stock >= 0),

    -- Media
    image_url varchar(1024),

    -- Ownership (multi-tenant ready)
    owner_id uuid references users(id) on delete set null,

    created_at timestamp with time zone not null default now(),
    updated_at timestamp with time zone not null default now(),

    constraint products_type_check
        check (type in ('COURSE', 'DIGITAL', 'PHYSICAL')),

    constraint products_status_check
        check (status in ('DRAFT', 'PUBLISHED', 'ARCHIVED'))
);

create index if not exists idx_products_type
    on products(type);

create index if not exists idx_products_status
    on products(status);

create index if not exists idx_products_owner
    on products(owner_id);
