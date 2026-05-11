-- ============================================================
-- V4__restore_demo_password.sql
-- Restore demo user password hash back to the known working
-- value (BCrypt of "password") that V3 incorrectly replaced.
-- ============================================================

UPDATE users
SET password_hash = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi'
WHERE email = 'demo@emoney.app';
