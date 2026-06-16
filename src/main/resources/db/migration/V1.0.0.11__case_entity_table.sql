
CREATE TABLE public.case_entity (
    id SERIAL PRIMARY KEY, -- Change VARCHAR(64) to BIGINT to match Long in the entity class
    -- Basic personal info
    last_name VARCHAR(64),
    first_name VARCHAR(64),
    full_name VARCHAR(64),
    gender VARCHAR(16),

    -- Birth info
    birth_year VARCHAR(4),  -- If birth year is stored as a string (e.g., "1990")
    birth_year_roc VARCHAR(4),  -- ROC stands for the Republic of China calendar year
    birth_month VARCHAR(2),  -- Storing as a string (if "01" for January, etc.)
    birth_day VARCHAR(2),  -- Storing as a string (if "01" for the 1st day, etc.)

   -- Contact info
    mobile_num VARCHAR(16),  -- Storing phone numbers as strings due to formatting
    landline_num VARCHAR(16),
    office_num VARCHAR(16),
    residence VARCHAR(16),

    -- Case metadata
    case_type VARCHAR(64),

    -- Background
    family_income VARCHAR(64),  -- Income level (e.g., Low, Medium, High)
    income_source VARCHAR(128), -- Source of income (e.g., Employment, Pension)
    cohabitants VARCHAR(256), -- Relationship info (can store comma-separated list)
    health_status VARCHAR(256),  -- Short health/mental summary
    situation_description TEXT,  -- Longer text for describing situation
    needs TEXT,   -- Longer text for describing needs
    treatment TEXT,   -- Longer text for describing treatment plan

    -- Audit fields
    status VARCHAR(64) NOT NULL DEFAULT 'ACTIVE',  -- Expiry date for the case
    create_date TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    create_user VARCHAR(300) NOT NULL DEFAULT 'SYSTEM',
    update_date TIMESTAMPTZ,  -- Timestamp of the last update
    update_user VARCHAR(300)  -- The user who last updated the record

);


ALTER SEQUENCE case_entity_id_seq RESTART WITH 100001;