ALTER TABLE app_user
    ADD COLUMN must_change_password TINYINT(1) NOT NULL DEFAULT 0,
    ADD COLUMN activated_at TIMESTAMP NULL,
    ADD COLUMN password_changed_at TIMESTAMP NULL;
