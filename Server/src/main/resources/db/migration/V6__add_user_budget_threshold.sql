-- ============================================================
-- V6__add_user_budget_threshold.sql
-- Add user-configurable budget threshold preference
-- ============================================================

ALTER TABLE users ADD COLUMN budget_threshold INT NOT NULL DEFAULT 80;
