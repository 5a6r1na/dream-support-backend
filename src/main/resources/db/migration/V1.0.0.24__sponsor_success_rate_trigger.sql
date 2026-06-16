-- 1. Create the function
CREATE OR REPLACE FUNCTION update_sponsor_success_rate()
RETURNS TRIGGER AS $$
DECLARE
    v_case_type VARCHAR(64);
BEGIN
    -- Get the case type from CASE_ENTITY
    SELECT case_type INTO v_case_type
    FROM case_entity
    WHERE id = NEW.case_id;

    -- Insert or update the sponsor_success_rate record
    INSERT INTO sponsor_success_rate (
        case_type, sponsor_id, total_applications, successful_applications
    )
    VALUES (
        v_case_type,
        NEW.sponsor_id,
        1,
        CASE WHEN NEW.result = '1' THEN 1 ELSE 0 END
    )
    ON CONFLICT (case_type, sponsor_id)
    DO UPDATE SET
        total_applications = sponsor_success_rate.total_applications + 1,
        successful_applications = sponsor_success_rate.successful_applications +
            CASE WHEN NEW.result = '1' THEN 1 ELSE 0 END,
        last_updated = CURRENT_TIMESTAMP;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- 2. Attach the trigger
CREATE TRIGGER trg_update_sponsor_success_rate
AFTER INSERT ON case_history
FOR EACH ROW
EXECUTE FUNCTION update_sponsor_success_rate();
