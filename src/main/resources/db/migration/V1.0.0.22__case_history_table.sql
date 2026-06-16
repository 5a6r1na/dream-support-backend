CREATE TABLE public.case_history (
    id SERIAL PRIMARY KEY,
    case_id INTEGER NOT NULL,
    sponsor_id INTEGER NOT NULL,
    apply_time VARCHAR(32) NOT NULL,
    result VARCHAR(100) NOT NULL,

    status VARCHAR(64) NOT NULL DEFAULT 'ACTIVE',  -- Expiry date for the record
    create_date TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    create_user VARCHAR(300) NOT NULL DEFAULT 'SYSTEM',
    update_date TIMESTAMPTZ,
    update_user VARCHAR(300),

    CONSTRAINT fk_case FOREIGN KEY (case_id) REFERENCES public.case_entity(id),
    CONSTRAINT fk_sponsor FOREIGN KEY (sponsor_id) REFERENCES public.sponsor(id) -- assuming a sponsor table exists
);

ALTER SEQUENCE case_history_id_seq RESTART WITH 100001;