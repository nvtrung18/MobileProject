-- ============================================================
-- V3__fix_demo_password.sql
-- Fix demo user password hash to match "demo1234"
-- (V2 used the Laravel placeholder hash which maps to "password")
-- ============================================================

UPDATE users
SET password_hash = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'
WHERE email = 'demo@emoney.app';

-- Hash above is BCrypt(cost=10) of: demo1234
