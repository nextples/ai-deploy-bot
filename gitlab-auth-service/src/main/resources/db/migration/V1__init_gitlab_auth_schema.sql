create table gitlab_link_requests (
    id uuid primary key,
    telegram_user_id varchar(64) not null,
    link_token varchar(128) not null unique,
    state varchar(128) not null unique,
    status varchar(32) not null,
    expires_at timestamp with time zone not null,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null,
    failure_code varchar(64),
    failure_reason text
);

create index idx_gitlab_link_requests_telegram_user_id on gitlab_link_requests (telegram_user_id);
create index idx_gitlab_link_requests_expires_at on gitlab_link_requests (expires_at);

create table gitlab_account_links (
    id uuid primary key,
    telegram_user_id varchar(64) not null unique,
    gitlab_user_id bigint not null,
    gitlab_username varchar(255) not null,
    status varchar(32) not null,
    encrypted_access_token text,
    encrypted_refresh_token text,
    scope_raw varchar(500),
    expires_at timestamp with time zone,
    linked_at timestamp with time zone not null,
    updated_at timestamp with time zone not null,
    last_refreshed_at timestamp with time zone,
    unlinked_at timestamp with time zone,
    last_error_code varchar(64),
    last_error_details text
);

create index idx_gitlab_account_links_gitlab_user_id on gitlab_account_links (gitlab_user_id);
