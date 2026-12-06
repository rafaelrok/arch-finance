create table if not exists consents (
    id uuid primary key,
    subject varchar(40) not null,
    scopes varchar(80) not null,
    expires_at timestamptz not null,
    revoked_at timestamptz
);
