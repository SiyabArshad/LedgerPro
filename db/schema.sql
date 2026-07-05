-- LedgerPro schema
-- Double-entry design: every transaction has ONE debit account and ONE credit account.
-- Balances are never stored directly on the account row — they are derived from
-- the transactions table. This avoids the classic bug where a stored "balance"
-- column drifts out of sync with the actual entries.

CREATE TABLE accounts (
    id              SERIAL PRIMARY KEY,
    name            VARCHAR(100) NOT NULL UNIQUE,
    type            VARCHAR(20) NOT NULL CHECK (type IN ('ASSET','LIABILITY','EQUITY','INCOME','EXPENSE')),
    opening_balance NUMERIC(14,2) NOT NULL DEFAULT 0,
    created_at      TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE transactions (
    id                SERIAL PRIMARY KEY,
    txn_date          DATE NOT NULL DEFAULT CURRENT_DATE,
    description       VARCHAR(255) NOT NULL,
    debit_account_id  INTEGER NOT NULL REFERENCES accounts(id),
    credit_account_id INTEGER NOT NULL REFERENCES accounts(id),
    amount            NUMERIC(14,2) NOT NULL CHECK (amount > 0),
    created_at        TIMESTAMP NOT NULL DEFAULT now(),
    CHECK (debit_account_id <> credit_account_id)
);

-- Seed a minimal chart of accounts to demo with
INSERT INTO accounts (name, type, opening_balance) VALUES
 ('Cash',            'ASSET',    1000.00),
 ('Bank',            'ASSET',    5000.00),
 ('Owner Equity',    'EQUITY',   6000.00),
 ('Sales Revenue',   'INCOME',      0.00),
 ('Office Supplies', 'EXPENSE',     0.00);
