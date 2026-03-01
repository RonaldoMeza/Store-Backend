-- Course-specific details stored separately to keep products generic
create table if not exists course_details (
    product_id uuid primary key
        references products(id) on delete cascade,

    -- Nivel del curso
    level varchar(20) not null,  -- BASIC | INTERMEDIATE | ADVANCED

    -- Idioma principal del curso (código ISO)
    language_code varchar(10) not null,  -- 'es', 'es-PE', 'en', etc.

    -- Datos académicos
    total_lessons integer check (total_lessons is null or total_lessons >= 0),
    total_duration_minutes integer check (total_duration_minutes is null or total_duration_minutes >= 0),

    -- Detalle para marketing
    requirements text,
    what_you_will_learn text,
    target_audience text,

    -- Intro video (id del asset en sistema de video)
    preview_video_asset_id varchar(255),

    created_at timestamp with time zone not null default now(),
    updated_at timestamp with time zone not null default now(),

    constraint course_details_level_check
        check (level in ('BASIC', 'INTERMEDIATE', 'ADVANCED'))
);

-- Índices útiles para filtros comunes en navegación de cursos
create index if not exists idx_course_details_level
    on course_details(level);

create index if not exists idx_course_details_language_code
    on course_details(language_code);

-- Mantener updated_at actualizado en updates
create trigger trg_course_details_updated_at
before update on course_details
for each row
execute function set_updated_at();
