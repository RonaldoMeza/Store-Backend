create table if not exists product_categories (
    product_id uuid not null references products(id) on delete cascade,
    category_id uuid not null references categories(id) on delete cascade,

    primary key (product_id, category_id)
);

create index if not exists idx_product_categories_category
    on product_categories(category_id);

create index if not exists idx_product_categories_product
    on product_categories(product_id);
