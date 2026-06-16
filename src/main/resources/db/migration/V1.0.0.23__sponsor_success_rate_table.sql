CREATE TABLE public.sponsor_success_rate (
    id SERIAL PRIMARY KEY,
    case_type VARCHAR(64) NOT NULL,
    sponsor_id INTEGER NOT NULL REFERENCES sponsor(id),
    total_applications INT NOT NULL DEFAULT 0,
    successful_applications INT NOT NULL DEFAULT 0,
    success_rate NUMERIC(5,2) GENERATED ALWAYS AS (
        CASE
            WHEN total_applications = 0 THEN 0
            ELSE ROUND((successful_applications::NUMERIC / total_applications::NUMERIC) * 100, 2)
        END
    ) STORED,
    last_updated TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT case_success_rate_unique UNIQUE (case_type, sponsor_id)
);
