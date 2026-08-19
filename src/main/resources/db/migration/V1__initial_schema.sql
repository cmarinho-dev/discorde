create table users (
    id uuid primary key,
    username varchar(32) not null,
    email varchar(254) not null,
    password_hash varchar(100) not null,
    created_at timestamp with time zone not null,
    constraint uk_users_username unique (username),
    constraint uk_users_email unique (email)
);

create table community_servers (
    id uuid primary key,
    name varchar(100) not null,
    owner_id uuid not null references users(id),
    created_at timestamp with time zone not null
);

create table memberships (
    id uuid primary key,
    server_id uuid not null references community_servers(id) on delete cascade,
    user_id uuid not null references users(id) on delete cascade,
    joined_at timestamp with time zone not null,
    constraint uk_membership_server_user unique (server_id, user_id)
);

create table channels (
    id uuid primary key,
    server_id uuid not null references community_servers(id) on delete cascade,
    name varchar(100) not null,
    created_at timestamp with time zone not null,
    constraint uk_channel_server_name unique (server_id, name)
);

create table messages (
    id uuid primary key,
    channel_id uuid not null references channels(id) on delete cascade,
    author_id uuid not null references users(id),
    content varchar(2000) not null,
    created_at timestamp with time zone not null
);

create index idx_memberships_user on memberships(user_id);
create index idx_channels_server on channels(server_id);
create index idx_messages_channel_created on messages(channel_id, created_at desc, id desc);
