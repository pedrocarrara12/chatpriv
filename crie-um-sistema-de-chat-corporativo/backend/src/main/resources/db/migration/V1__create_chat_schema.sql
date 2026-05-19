create table users (
    id uuid primary key,
    username varchar(120) not null unique,
    display_name varchar(180) not null,
    email varchar(180),
    department varchar(180),
    online boolean not null default false,
    created_at timestamptz not null,
    updated_at timestamptz not null
);

create table conversations (
    id uuid primary key,
    participant_a_id uuid not null references users(id),
    participant_b_id uuid not null references users(id),
    created_at timestamptz not null,
    updated_at timestamptz not null,
    constraint uk_conversation_participants unique (participant_a_id, participant_b_id),
    constraint chk_conversation_distinct_users check (participant_a_id <> participant_b_id)
);

create table messages (
    id uuid primary key,
    conversation_id uuid not null references conversations(id),
    sender_id uuid not null references users(id),
    recipient_id uuid not null references users(id),
    content varchar(4000) not null,
    sent_at timestamptz not null,
    read_at timestamptz
);

create index idx_users_display_name on users(display_name);
create index idx_conversations_participant_a on conversations(participant_a_id);
create index idx_conversations_participant_b on conversations(participant_b_id);
create index idx_messages_conversation_sent_at on messages(conversation_id, sent_at);
create index idx_messages_recipient_read_at on messages(recipient_id, read_at);
