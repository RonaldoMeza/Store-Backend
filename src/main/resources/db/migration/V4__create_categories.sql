create table if not exists categories (
    id uuid primary key default gen_random_uuid(),

    name varchar(150) not null,
    slug varchar(150) not null unique,
    description text,

    parent_id uuid references categories(id) on delete set null,

    created_at timestamp with time zone not null default now(),
    updated_at timestamp with time zone not null default now(),

    constraint categories_name_check
        check (length(trim(name)) > 0),

    constraint categories_slug_check
        check (length(trim(slug)) > 0)
);

create index if not exists idx_categories_parent_id
    on categories(parent_id);

create trigger trg_categories_updated_at
before update on categories
for each row
execute function set_updated_at();
