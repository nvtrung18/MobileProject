-- ============================================================
-- V1__init_schema.sql
-- EMoney Expense Manager - Initial Database Schema
-- ============================================================

-- ─────────────────────────────────────────
-- 1. USERS
-- ─────────────────────────────────────────
CREATE TABLE users (
    id            BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    email         TEXT        NOT NULL UNIQUE,
    password_hash TEXT        NOT NULL,
    full_name     TEXT,
    role          TEXT        NOT NULL DEFAULT 'USER',    -- USER | ADMIN
    status        TEXT        NOT NULL DEFAULT 'ACTIVE',  -- ACTIVE | INACTIVE | SUSPENDED
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- ─────────────────────────────────────────
-- 2. CATEGORIES
-- user_id NULL  = global / system-default category
-- user_id NOT NULL = custom category created by that user
-- ─────────────────────────────────────────
CREATE TABLE categories (
    id      BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    user_id BIGINT REFERENCES users (id) ON DELETE CASCADE,
    name    TEXT NOT NULL,
    type    TEXT NOT NULL,  -- INCOME | EXPENSE
    color   TEXT,           -- hex code, e.g. #FF6B6B
    icon    TEXT            -- icon identifier string
);

-- ─────────────────────────────────────────
-- 3. TRANSACTIONS
-- ─────────────────────────────────────────
CREATE TABLE transactions (
    id               BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    user_id          BIGINT      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    category_id      BIGINT      REFERENCES categories (id) ON DELETE SET NULL,
    amount           NUMERIC(15, 2) NOT NULL,
    type             TEXT        NOT NULL,               -- INCOME | EXPENSE
    transaction_date DATE        NOT NULL,
    note             TEXT,
    source           TEXT        NOT NULL DEFAULT 'MANUAL', -- MANUAL | OCR | AI
    created_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at       TIMESTAMPTZ                         -- NULL = active (soft delete)
);

-- ─────────────────────────────────────────
-- 4. BUDGETS
-- month + year stored separately for clean numeric filtering/grouping
-- ─────────────────────────────────────────
CREATE TABLE budgets (
    id           BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    user_id      BIGINT      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    category_id  BIGINT      REFERENCES categories (id) ON DELETE SET NULL,
    limit_amount NUMERIC(15, 2) NOT NULL,
    month        SMALLINT    NOT NULL CHECK (month BETWEEN 1 AND 12),
    year         SMALLINT    NOT NULL,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (user_id, category_id, month, year)  -- one budget per category per month
);

-- ─────────────────────────────────────────
-- 5. SAVINGS GOALS
-- ─────────────────────────────────────────
CREATE TABLE savings_goals (
    id            BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    user_id       BIGINT      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    name          TEXT        NOT NULL,
    target_amount NUMERIC(15, 2) NOT NULL,
    saved_amount  NUMERIC(15, 2) NOT NULL DEFAULT 0,
    deadline      DATE        NOT NULL,
    is_completed  BOOLEAN     NOT NULL DEFAULT FALSE,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- ─────────────────────────────────────────
-- 6. ATTACHMENTS
-- Linked to a transaction (receipt image, etc.)
-- user_id kept for orphan recovery if transaction is deleted
-- ─────────────────────────────────────────
CREATE TABLE attachments (
    id             BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    transaction_id BIGINT      REFERENCES transactions (id) ON DELETE SET NULL,
    user_id        BIGINT      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    file_path      TEXT        NOT NULL,
    file_type      TEXT,                -- e.g. image/jpeg, image/png
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- ─────────────────────────────────────────
-- 7. NOTIFICATIONS
-- ─────────────────────────────────────────
CREATE TABLE notifications (
    id          BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    user_id     BIGINT      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    title       TEXT        NOT NULL,
    message     TEXT        NOT NULL,
    type        TEXT,                   -- BUDGET | SAVING | REMINDER
    read_status BOOLEAN     NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- ─────────────────────────────────────────
-- 8. AUDIT LOGS
-- Records who did what to which entity and what changed
-- user_id SET NULL on user deletion to preserve audit history
-- ─────────────────────────────────────────
CREATE TABLE audit_logs (
    id          BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    user_id     BIGINT      REFERENCES users (id) ON DELETE SET NULL,
    action      TEXT        NOT NULL,   -- e.g. CREATE_TRANSACTION, DELETE_BUDGET
    entity_type TEXT,                   -- e.g. Transaction, Budget
    entity_id   BIGINT,                 -- ID of the affected row
    old_value   TEXT,                   -- JSON snapshot before change
    new_value   TEXT,                   -- JSON snapshot after change
    "timestamp" TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- ============================================================
-- INDEXES
-- ============================================================

-- transactions: most queried table, needs multiple indexes
CREATE INDEX idx_tx_user        ON transactions (user_id);
CREATE INDEX idx_tx_category    ON transactions (category_id);
CREATE INDEX idx_tx_date        ON transactions (transaction_date);
CREATE INDEX idx_tx_type        ON transactions (type);
CREATE INDEX idx_tx_active      ON transactions (user_id) WHERE deleted_at IS NULL;

-- budgets: frequently queried by month/year
CREATE INDEX idx_budgets_user_period ON budgets (user_id, year, month);

-- savings goals
CREATE INDEX idx_goals_user       ON savings_goals (user_id);
CREATE INDEX idx_goals_incomplete ON savings_goals (user_id) WHERE is_completed = FALSE;

-- categories
CREATE INDEX idx_categories_user ON categories (user_id);

-- notifications: queried by user + unread status
CREATE INDEX idx_notif_user_unread ON notifications (user_id, read_status);

-- audit logs
CREATE INDEX idx_audit_user   ON audit_logs (user_id);
CREATE INDEX idx_audit_entity ON audit_logs (entity_type, entity_id);
