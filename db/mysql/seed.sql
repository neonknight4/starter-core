-- starter-core seed.sql
-- Run after schema.sql. Populates initial data for a fresh installation.
-- NOTE: 102_seed_admin_local_login.sql (local dev admin) is intentionally
-- excluded — never insert local dev credentials into production.

-- Languages
INSERT INTO app_language (code, display_name, native_name, active, display_order) VALUES
('sr', 'Serbian', 'Srpski', 1, 10),
('en', 'English', 'English', 1, 20);

-- Default settings
INSERT INTO app_setting (setting_key, setting_value) VALUES
('registration.enabled',       'false'),
('email.verification.enabled', 'false');

-- Seed users (passwords: all are "Admin1234!" hashed with PBKDF2WithHmacSHA256)
-- Replace these hashes before deploying to production.
INSERT INTO app_user (email, password_hash, full_name, role, active) VALUES
('superadmin@example.com', '65536:b4c499310fee25835b1c199e683753ff:485481f7378a503e5f854f24b4ab24a631bed44c3899861d2614b8aba4d844b7', 'Starter Superadmin', 'SUPERADMIN', 1),
('admin@example.com',      '65536:61b531cb9feb9517d0ea0e431d8edafe:48062962fb38d0ebaaab0a46279c7f333c4c7441844d72ec2e289e3101a6430f', 'Starter Admin',      'ADMIN',      1),
('user@example.com',       '65536:18e561e630bda4662a7a4e94ed6f3eb7:93db76e36490df78d256460bc63c1f29acf7889b7638f60c3eec137d2857bc8a', 'Starter User',       'REGULAR_USER', 1);
