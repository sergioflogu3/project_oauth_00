-- Fuente: org/springframework/security/oauth2/server/authorization/oauth2-authorization-consent-schema.sql

CREATE TABLE oauth2_authorization_consent (
  registered_client_id  varchar(100)  NOT NULL,
  principal_name         varchar(200)  NOT NULL,
  authorities             varchar(1000) NOT NULL,
  PRIMARY KEY (registered_client_id, principal_name),
  CONSTRAINT fk_consent_registered_client
      FOREIGN KEY (registered_client_id)
          REFERENCES oauth2_registered_client (id)
);