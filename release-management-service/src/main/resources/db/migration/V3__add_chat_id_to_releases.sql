alter table releases add column chat_id varchar(128);

create index idx_releases_chat_actor_created_at_desc
    on releases (chat_id, actor_telegram_user_id, created_at desc);
