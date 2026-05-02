ALTER TABLE app_user
    ADD COLUMN email_token            VARCHAR(64) NULL,
    ADD COLUMN email_token_expires_at TIMESTAMP   NULL,
    ADD UNIQUE KEY uq_email_token (email_token);
