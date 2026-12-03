-- =====================================================================
-- V1: identity module baseline
--
-- app_user is a local identity anchor only. Keycloak owns authentication
-- and roles; this table stores no username, password or roles.
-- Rows are created just in time on first login (upsert on issuer+subject).
--
-- Audit columns (created_by/updated_by) and audit_event are deliberately
-- NOT here: the audit module comes later and will add them in its own
-- migration, using the system actor seeded below.
-- =====================================================================

CREATE TABLE app_user (
                          id             UUID         NOT NULL,
                          idp_issuer     VARCHAR(255) NOT NULL,
                          idp_subject    VARCHAR(255) NOT NULL,
                          display_name   VARCHAR(200),               -- snapshot of name / preferred_username claim
                          email          VARCHAR(320),               -- snapshot of email claim
                          active         BOOLEAN      NOT NULL DEFAULT TRUE,
                          last_login_at  TIMESTAMPTZ,
                          created_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
                          updated_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
                          version        BIGINT       NOT NULL DEFAULT 0,

                          CONSTRAINT pk_app_user              PRIMARY KEY (id),
                          CONSTRAINT uq_app_user_idp          UNIQUE (idp_issuer, idp_subject),
                          CONSTRAINT ck_app_user_issuer       CHECK (btrim(idp_issuer)  <> ''),
                          CONSTRAINT ck_app_user_subject      CHECK (btrim(idp_subject) <> ''),
                          CONSTRAINT ck_app_user_updated      CHECK (updated_at >= created_at)
);

COMMENT ON TABLE  app_user             IS 'Local identity anchor for Keycloak users (JIT-provisioned). No credentials or roles.';
COMMENT ON COLUMN app_user.idp_issuer  IS 'OIDC iss claim, e.g. https://auth.example/realms/rental. urn:rental:system is reserved.';
COMMENT ON COLUMN app_user.idp_subject IS 'OIDC sub claim; stable per user within an issuer.';
COMMENT ON COLUMN app_user.active      IS 'Local kill switch. FALSE blocks login even if Keycloak allows it.';

-- Case-insensitive lookup for admin screens; not unique (email is a snapshot, not an identity).
CREATE INDEX ix_app_user_email_lower ON app_user (lower(email)) WHERE email IS NOT NULL;

-- ---------------------------------------------------------------------
-- System actor: attributed for scheduled jobs, imports and seed data.
-- The issuer is a URN, so no Keycloak token can ever match this row.
-- The UUID must equal CurrentActorProvider.SYSTEM_ACTOR_ID.
-- ---------------------------------------------------------------------
INSERT INTO app_user (id, idp_issuer, idp_subject, display_name, email, active,
                      last_login_at, created_at, updated_at, version)
VALUES ('00000000-0000-0000-0000-000000000001',
        'urn:rental:system', 'system', 'System', NULL, TRUE,
        NULL, now(), now(), 0);
