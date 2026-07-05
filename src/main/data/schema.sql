-- =========================
-- USERS
-- =========================
CREATE TABLE users (
                       user_id       SERIAL PRIMARY KEY,
                       username      VARCHAR(50) UNIQUE NOT NULL,
                       email         VARCHAR(100) UNIQUE NOT NULL,
                       password_hash VARCHAR(255) NOT NULL,
                       role          VARCHAR(10) NOT NULL DEFAULT 'USER' CHECK (role IN ('USER','ADMIN')),
                       currency      VARCHAR(5) DEFAULT 'USD',
                       created_at    TIMESTAMP DEFAULT NOW()
);

-- =========================
-- ACCOUNTS (cash, bank, credit card, etc.)
-- =========================
CREATE TABLE accounts (
                          account_id    SERIAL PRIMARY KEY,
                          user_id       INT NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
                          account_name  VARCHAR(50) NOT NULL,
                          account_type  VARCHAR(20) NOT NULL CHECK (account_type IN ('CASH','BANK','CREDIT_CARD','SAVINGS')),
                          opening_balance NUMERIC(14,2) DEFAULT 0,
                          is_active     BOOLEAN DEFAULT TRUE,
                          created_at    TIMESTAMP DEFAULT NOW()
);

-- =========================
-- CATEGORIES
-- =========================
CREATE TABLE categories (
                            category_id   SERIAL PRIMARY KEY,
                            user_id       INT NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
                            name          VARCHAR(50) NOT NULL,
                            type          VARCHAR(10) NOT NULL CHECK (type IN ('INCOME','EXPENSE')),
                            UNIQUE(user_id, name)
);

-- =========================
-- TRANSACTIONS (the "event")
-- =========================
CREATE TABLE transactions (
                              transaction_id  SERIAL PRIMARY KEY,
                              user_id         INT NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
                              category_id     INT REFERENCES categories(category_id),
                              description     VARCHAR(255),
                              amount          NUMERIC(14,2) NOT NULL CHECK (amount > 0),
                              transaction_date DATE NOT NULL DEFAULT CURRENT_DATE,
                              created_at      TIMESTAMP DEFAULT NOW()
);

-- =========================
-- TRANSACTION ENTRIES (double-entry: debit + credit rows)
-- Every transaction MUST have exactly one DEBIT and one CREDIT entry
-- =========================
CREATE TABLE transaction_entries (
                                     entry_id        SERIAL PRIMARY KEY,
                                     transaction_id  INT NOT NULL REFERENCES transactions(transaction_id) ON DELETE CASCADE,
                                     account_id      INT NOT NULL REFERENCES accounts(account_id),
                                     entry_type      VARCHAR(6) NOT NULL CHECK (entry_type IN ('DEBIT','CREDIT')),
                                     amount          NUMERIC(14,2) NOT NULL CHECK (amount > 0)
);

-- =========================
-- BUDGETS
-- =========================
CREATE TABLE budgets (
                         budget_id     SERIAL PRIMARY KEY,
                         user_id       INT NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
                         category_id   INT NOT NULL REFERENCES categories(category_id),
                         month         INT NOT NULL CHECK (month BETWEEN 1 AND 12),
    year          INT NOT NULL,
    limit_amount  NUMERIC(14,2) NOT NULL,
    UNIQUE(user_id, category_id, month, year)
);

-- =========================
-- RECURRING TRANSACTIONS
-- =========================
CREATE TABLE recurring_transactions (
                                        recurring_id     SERIAL PRIMARY KEY,
                                        user_id          INT NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
                                        from_account_id  INT NOT NULL REFERENCES accounts(account_id),
                                        to_account_id    INT NOT NULL REFERENCES accounts(account_id),
                                        category_id      INT REFERENCES categories(category_id),
                                        amount           NUMERIC(14,2) NOT NULL,
                                        description      VARCHAR(255),
                                        frequency        VARCHAR(10) NOT NULL CHECK (frequency IN ('DAILY','WEEKLY','MONTHLY')),
                                        next_run_date    DATE NOT NULL,
                                        is_active        BOOLEAN DEFAULT TRUE
);

-- =========================
-- AUDIT LOG
-- =========================
CREATE TABLE audit_log (
                           audit_id      SERIAL PRIMARY KEY,
                           user_id       INT REFERENCES users(user_id),
                           action        VARCHAR(20) NOT NULL,   -- CREATE, UPDATE, DELETE, LOGIN
                           entity        VARCHAR(50) NOT NULL,   -- 'transaction', 'account', etc.
                           entity_id     INT,
                           details        TEXT,
                           created_at    TIMESTAMP DEFAULT NOW()
);