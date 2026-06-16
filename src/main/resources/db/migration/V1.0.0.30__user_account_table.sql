-- V1.0.0.30__user_account_table.sql
-- Introduces the user_account table that backs application login.
-- The seeded admin row (username "admin", password "changeme") exists so the
-- system can be logged into immediately on a fresh install. The password MUST
-- be rotated before any non-development deployment.

CREATE TABLE IF NOT EXISTS public.user_account (
    id              SERIAL PRIMARY KEY,
    username        VARCHAR(64)  NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,          -- BCrypt hash
    full_name       VARCHAR(128),
    email           VARCHAR(255),
    role            VARCHAR(32)  NOT NULL DEFAULT 'ADMIN',  -- ADMIN | WORKER
    status          VARCHAR(16)  NOT NULL DEFAULT 'ACTIVE', -- ACTIVE | EXPIRE
    last_login_at   TIMESTAMPTZ,
    create_date     TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    create_user     VARCHAR(64)  NOT NULL DEFAULT 'SYSTEM',
    update_date     TIMESTAMPTZ,
    update_user     VARCHAR(64)
);

CREATE INDEX IF NOT EXISTS idx_user_account_status ON public.user_account(status);

-- Seed admin. Password is "changeme" (BCrypt cost 10).
-- Rotate this row before opening the system to anyone else.
INSERT INTO public.user_account (username, password_hash, full_name, email, role)
VALUES (
    'admin',
    '$2b$10$0KI10DVyim92TXeaigKaeuWccILhJ4Tm3zpPPiVgdYn6c3OY2CjcS',
    'System Administrator',
    'admin@dream-support.local',
    'ADMIN'
)
ON CONFLICT (username) DO NOTHING;

ALTER SEQUENCE user_account_id_seq RESTART WITH 1001;
