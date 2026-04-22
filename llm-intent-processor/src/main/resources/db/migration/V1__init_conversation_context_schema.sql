create table conversation_context_snapshots (
    scope_key varchar(255) primary key,
    version bigint,
    source_channel varchar(64) not null,
    chat_id varchar(128) not null,
    telegram_user_id varchar(128) not null,
    chat_type varchar(64),
    last_command_type varchar(64),
    last_release_version varchar(64),
    last_pipeline_id bigint,
    last_deployment_id varchar(128),
    last_environment varchar(64),
    last_result_status varchar(64),
    active_release_version varchar(64),
    active_pipeline_id bigint,
    active_deployment_id varchar(128),
    active_status varchar(64),
    last_message_id varchar(128),
    last_reply_to_message_id varchar(128),
    last_update_id bigint,
    last_correlation_id varchar(128),
    updated_at timestamptz not null
);

create index idx_context_snapshots_chat_user on conversation_context_snapshots (chat_id, telegram_user_id, updated_at desc);
