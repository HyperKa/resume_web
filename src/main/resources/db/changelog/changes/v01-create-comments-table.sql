--liquibase formatted sql
--changeset nikita_kornev:01

CREATE TABLE comments (
    id BIGSERIAL PRIMARY KEY,
    author VARCHAR(255) NOT NULL,
    comment VARCHAR(255) NOT NULL,
    created_at TIMESTAMP default NOW()
);