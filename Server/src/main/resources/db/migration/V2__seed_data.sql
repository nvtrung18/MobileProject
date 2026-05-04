-- ============================================================
-- V2__seed_data.sql
-- Sample data for development and frontend integration testing
-- ============================================================

-- Global / system categories (no user_id)
INSERT INTO categories (name, type, color, icon) VALUES
('Food & Drink',    'EXPENSE', '#FF6B6B', 'restaurant'),
('Transport',       'EXPENSE', '#FFA07A', 'directions_car'),
('Shopping',        'EXPENSE', '#FFD700', 'shopping_bag'),
('Entertainment',   'EXPENSE', '#9B59B6', 'movie'),
('Health',          'EXPENSE', '#2ECC71', 'local_hospital'),
('Bills & Utilities','EXPENSE','#3498DB', 'receipt'),
('Education',       'EXPENSE', '#1ABC9C', 'school'),
('Salary',          'INCOME',  '#27AE60', 'work'),
('Freelance',       'INCOME',  '#F39C12', 'laptop'),
('Investment',      'INCOME',  '#16A085', 'trending_up'),
('Gift',            'INCOME',  '#E91E63', 'card_giftcard'),
('Other',           'EXPENSE', '#95A5A6', 'more_horiz');

-- Demo user (password: demo1234)
INSERT INTO users (email, password_hash, full_name, role, status) VALUES
('demo@emoney.app',
 '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
 'Demo User', 'USER', 'ACTIVE');

-- Demo user transactions (past 3 months for dashboard testing)
DO $$
DECLARE
  uid BIGINT;
  food_id BIGINT;
  salary_id BIGINT;
  transport_id BIGINT;
BEGIN
  SELECT id INTO uid FROM users WHERE email = 'demo@emoney.app';
  SELECT id INTO food_id FROM categories WHERE name = 'Food & Drink' AND user_id IS NULL;
  SELECT id INTO salary_id FROM categories WHERE name = 'Salary' AND user_id IS NULL;
  SELECT id INTO transport_id FROM categories WHERE name = 'Transport' AND user_id IS NULL;

  -- Current month income
  INSERT INTO transactions (user_id, category_id, amount, type, transaction_date, note, source)
  VALUES (uid, salary_id, 5000000, 'INCOME', date_trunc('month', CURRENT_DATE)::date, 'Monthly salary', 'MANUAL');

  -- Some expenses this month
  INSERT INTO transactions (user_id, category_id, amount, type, transaction_date, note, source) VALUES
  (uid, food_id,      85000, 'EXPENSE', CURRENT_DATE - 1, 'Lunch at Bun Bo Hue', 'MANUAL'),
  (uid, food_id,      120000,'EXPENSE', CURRENT_DATE - 2, 'Coffee & breakfast',   'MANUAL'),
  (uid, transport_id, 45000, 'EXPENSE', CURRENT_DATE - 2, 'Grab bike',            'MANUAL'),
  (uid, food_id,      200000,'EXPENSE', CURRENT_DATE - 3, 'Dinner with friends',  'MANUAL'),
  (uid, transport_id, 90000, 'EXPENSE', CURRENT_DATE - 4, 'Petrol refill',        'MANUAL');

  -- Budget for this month
  INSERT INTO budgets (user_id, category_id, limit_amount, month, year)
  VALUES
  (uid, food_id,      800000, EXTRACT(MONTH FROM CURRENT_DATE)::smallint, EXTRACT(YEAR FROM CURRENT_DATE)::smallint),
  (uid, transport_id, 400000, EXTRACT(MONTH FROM CURRENT_DATE)::smallint, EXTRACT(YEAR FROM CURRENT_DATE)::smallint);

  -- Savings goal
  INSERT INTO savings_goals (user_id, name, target_amount, saved_amount, deadline)
  VALUES (uid, 'New Laptop', 15000000, 3000000, CURRENT_DATE + INTERVAL '90 days');

END $$;
