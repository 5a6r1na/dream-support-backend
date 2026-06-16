-- V1.0.0.31__permission_group_table.sql
-- Adds the permission_group table and links it from user_account.
--
-- A permission group is a named bundle of permission tokens (stored as a
-- comma-separated string in `permissions`). Tokens follow the convention
-- <MODULE>_<ACTION>, where MODULE is one of CASE_MANAGEMENT,
-- SPONSOR_MANAGEMENT, ACCOUNT_MANAGEMENT and ACTION is READ, WRITE, or DELETE.
--
-- The seed inserts three groups:
--   - Admin:     every permission, including account management
--   - Worker:    case + sponsor read/write (no delete, no account mgmt)
--   - Read-only: read access to cases and sponsors only

CREATE TABLE IF NOT EXISTS public.permission_group (
    id              SERIAL PRIMARY KEY,
    name            VARCHAR(64)  NOT NULL UNIQUE,
    description     VARCHAR(255),
    permissions     TEXT         NOT NULL DEFAULT '',
    status          VARCHAR(16)  NOT NULL DEFAULT 'ACTIVE',
    create_date     TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    create_user     VARCHAR(64)  NOT NULL DEFAULT 'SYSTEM',
    update_date     TIMESTAMPTZ,
    update_user     VARCHAR(64)
);

CREATE INDEX IF NOT EXISTS idx_permission_group_status ON public.permission_group(status);

INSERT INTO public.permission_group (name, description, permissions)
VALUES
    ('Admin',
     'Full access. Can manage accounts, permission groups, cases and sponsors.',
     'CASE_MANAGEMENT_READ,CASE_MANAGEMENT_WRITE,CASE_MANAGEMENT_DELETE,'
     || 'SPONSOR_MANAGEMENT_READ,SPONSOR_MANAGEMENT_WRITE,SPONSOR_MANAGEMENT_DELETE,'
     || 'ACCOUNT_MANAGEMENT_READ,ACCOUNT_MANAGEMENT_WRITE,ACCOUNT_MANAGEMENT_DELETE'),
    ('Worker',
     'Standard case worker. Can read and edit cases and sponsors.',
     'CASE_MANAGEMENT_READ,CASE_MANAGEMENT_WRITE,'
     || 'SPONSOR_MANAGEMENT_READ,SPONSOR_MANAGEMENT_WRITE'),
    ('ReadOnly',
     'Read-only access to case and sponsor data.',
     'CASE_MANAGEMENT_READ,SPONSOR_MANAGEMENT_READ')
ON CONFLICT (name) DO NOTHING;

-- Link user_account to permission_group.
ALTER TABLE public.user_account
    ADD COLUMN IF NOT EXISTS permission_group_id INT REFERENCES public.permission_group(id);

CREATE INDEX IF NOT EXISTS idx_user_account_permission_group_id
    ON public.user_account(permission_group_id);

-- Map the seeded admin to the Admin group.
UPDATE public.user_account
   SET permission_group_id = (SELECT id FROM public.permission_group WHERE name = 'Admin')
 WHERE username = 'admin'
   AND permission_group_id IS NULL;
