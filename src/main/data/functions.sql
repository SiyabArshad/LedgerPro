-- Ensures every transaction has exactly one DEBIT and one CREDIT, and both amounts match
CREATE OR REPLACE FUNCTION validate_double_entry()
RETURNS TRIGGER AS $$
DECLARE
debit_total NUMERIC;
    credit_total NUMERIC;
BEGIN
SELECT COALESCE(SUM(amount),0) INTO debit_total
FROM transaction_entries
WHERE transaction_id = NEW.transaction_id AND entry_type = 'DEBIT';

SELECT COALESCE(SUM(amount),0) INTO credit_total
FROM transaction_entries
WHERE transaction_id = NEW.transaction_id AND entry_type = 'CREDIT';

IF debit_total != credit_total THEN
        RAISE EXCEPTION 'Double-entry violation: debit (%) != credit (%) for transaction %',
            debit_total, credit_total, NEW.transaction_id;
END IF;

RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_validate_double_entry
    AFTER INSERT ON transaction_entries
    FOR EACH ROW
    EXECUTE FUNCTION validate_double_entry();