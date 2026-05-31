-- ============================================================
-- V7__add_user_fcm_tokens.sql
-- Add user_fcm_tokens table for push notifications
-- ============================================================

CREATE TABLE user_fcm_tokens (
    id SERIAL PRIMARY KEY,
    user_id INT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    fcm_token VARCHAR(255) NOT NULL UNIQUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);
