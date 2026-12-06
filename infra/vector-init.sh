#!/bin/sh
set -eu

psql -v ON_ERROR_STOP=1 -v writer_pass="$VECTOR_WRITER_PASSWORD" \
  -v reader_pass="$VECTOR_READER_PASSWORD" --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" <<'SQL'
create extension if not exists vector;
create role rag_writer login password :'writer_pass';
create role rag_reader login password :'reader_pass';
revoke connect on database knowledge from public;
grant connect on database knowledge to rag_writer, rag_reader;
revoke create on schema public from public;

create table regulations (
    embedding_id uuid primary key,
    embedding vector not null,
    text text not null,
    metadata json not null
);
create index regulations_metadata_idx on regulations ((metadata->>'embedding_space'), (metadata->>'status'));
grant select, insert, delete on regulations to rag_writer;
grant select on regulations to rag_reader;
SQL
