CREATE TABLE sponsor (
    id SERIAL PRIMARY KEY,
    name VARCHAR(64),
    organization VARCHAR(64),
    type VARCHAR(64),
    url VARCHAR(255),
    memo VARCHAR(255),
    filePath VARCHAR(255),
    create_date TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    create_user VARCHAR(300) NOT NULL DEFAULT 'SYSTEM',
    update_date TIMESTAMPTZ,  -- Timestamp of the last update
    update_user VARCHAR(300),  -- The user who last updated the record
    status VARCHAR(64) NOT NULL DEFAULT 'ACTIVE'  -- Expiry date for the case
);

ALTER SEQUENCE sponsor_id_seq RESTART WITH 100001;