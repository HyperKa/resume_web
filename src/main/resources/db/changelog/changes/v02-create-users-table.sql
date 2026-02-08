--liquibase sql
--changeset nikita_kornev:02

CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL
);

--Первый админ с паролем tron
INSERT INTO users (username, password, role)
VALUES ('admin', '$2a$10$86Y3DtcN0XfUqXJ.Uf0pTeDymf35K7S8YI5.C5o2.fFk.YI6I6.OG', 'ROLE_ADMIN');