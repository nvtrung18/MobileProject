-- ============================================================
-- V8__alter_user_fcm_tokens_user_id.sql
-- Alter columns in user_fcm_tokens to match JPA's BIGINT expectation
-- ============================================================

ALTER TABLE user_fcm_tokens ALTER COLUMN id TYPE BIGINT;
ALTER TABLE user_fcm_tokens ALTER COLUMN user_id TYPE BIGINT;
