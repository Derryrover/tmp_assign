create table products (
    id bigserial primary key,
    created timestamp with time zone not null,
    updated timestamp with time zone not null,
    deleted boolean not null default false,
    body jsonb not null,
    body_search tsvector generated always as (
        jsonb_to_tsvector('english', body, '["string"]'::jsonb)
    ) stored
);

create index products_body_search_idx on products using gin (body_search);
