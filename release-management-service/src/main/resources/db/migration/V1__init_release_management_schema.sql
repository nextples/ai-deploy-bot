create table releases (
    id uuid primary key,
    release_version varchar(32) not null,
    release_fingerprint varchar(64) not null,
    environment varchar(64) not null,
    status varchar(32) not null,
    failure_reason varchar(64),
    created_at timestamptz not null,
    updated_at timestamptz not null
);

create unique index uq_releases_release_version on releases (release_version);
create index idx_releases_environment_created_at_desc on releases (environment, created_at desc);

create table release_items (
    id uuid primary key,
    release_id uuid not null references releases (id) on delete cascade,
    service_key varchar(32) not null,
    project_path varchar(255) not null,
    pipeline_id bigint not null,
    job_id bigint not null,
    job_name varchar(255) not null,
    ref varchar(255) not null,
    sha varchar(255) not null,
    image_repository varchar(500) not null,
    image_tag varchar(255) not null,
    image_digest varchar(255),
    image_ref varchar(700) not null,
    fallback_ref varchar(700),
    built_at timestamptz not null
);

create unique index uq_release_items_release_service on release_items (release_id, service_key);

create table deployments (
    id uuid primary key,
    release_id uuid not null unique references releases (id) on delete cascade,
    pipeline_id bigint not null unique,
    status varchar(32) not null,
    failure_reason varchar(64),
    requested_at timestamptz not null,
    started_at timestamptz,
    finished_at timestamptz,
    updated_at timestamptz not null
);

create table failed_job_logs (
    id uuid primary key,
    deployment_id uuid not null references deployments (id) on delete cascade,
    pipeline_id bigint not null,
    job_id bigint not null,
    job_name varchar(255) not null,
    job_stage varchar(255),
    job_status varchar(64) not null,
    allow_failure boolean not null,
    job_web_url varchar(1000),
    started_at timestamptz,
    finished_at timestamptz,
    trace_available boolean not null,
    trace_text text,
    trace_error_message text,
    created_at timestamptz not null
);

create index idx_failed_job_logs_deployment_id on failed_job_logs (deployment_id);
create unique index uq_failed_job_logs_deployment_job on failed_job_logs (deployment_id, job_id);

create table release_version_counters (
    release_date date primary key,
    counter integer not null,
    updated_at timestamptz not null
);
