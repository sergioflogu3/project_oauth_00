-- V1: migración de verificación.
-- Objetivo: comprobar que Flyway se conecta y ejecuta.
-- En la clase 2 vendrán V2 (tablas OAuth2) y en la 3 V3 (users/authorities).

CREATE TABLE flyway_sanity_check (
                                     id          SERIAL PRIMARY KEY,
                                     description VARCHAR(200) NOT NULL,
                                     created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO flyway_sanity_check (description)
VALUES ('Flyway conectado correctamente a PostgreSQL');