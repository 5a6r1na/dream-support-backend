-- V1.0.0.32__audit_log_table.sql
--
-- Introduces:
--   1. An audit_log table recording every admin-side mutation (account CRUD,
--      permission group CRUD, status toggles). The application writes rows to
--      this table from AccountService / PermissionGroupService.
--
--   2. A documented third value 'DISABLED' for user_account.status. The
--      existing soft-delete flow continues to use 'EXPIRE'; an explicitly
--      disabled-but-not-deleted user is 'DISABLED'. Both are excluded from
--      authentication; only ACTIVE rows can log in.
--
-- Schema notes:
--   actor_user_id is intentionally not a FK — keeping the row immutable even
--   if the acting user is later deleted. Same for target_user_id.
--   payload stores a small JSON blob for the human-readable display of what
--   changed; it is not queried directly.

CREATE TABLE IF NOT EXISTS public.audit_log (
    id              BIGSERIAL PRIMARY KEY,
    actor_user_id   BIGINT,                          -- user_account.id of acting admin
    actor_username  VARCHAR(64)  NOT NULL,           -- denormalised actor login id
    action          VARCHAR(64)  NOT NULL,           -- e.g. 'ACCOUNT_CREATE'
    target_type     VARCHAR(32)  NOT NULL,           -- 'USER' | 'PERMISSION_GROUP'
    target_id       BIGINT,                          -- id of the affected row
    target_label    VARCHAR(255),                    -- human-readable target (login id / group name)
    payload         TEXT,                            -- optional JSON of relevant fields
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_audit_log_created_at ON public.audit_log(created_at DESC);
CREATE INDEX IF NOT EXISTS idx_audit_log_actor      ON public.audit_log(actor_user_id);
CREATE INDEX IF NOT EXISTS idx_audit_log_target     ON public.audit_log(target_type, target_id);
