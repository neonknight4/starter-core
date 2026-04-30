ALTER TABLE api_token
    ADD COLUMN refresh_token     VARCHAR(64) NULL AFTER token,
    ADD COLUMN refresh_expires_at TIMESTAMP  NULL AFTER expires_at,
    ADD UNIQUE KEY uq_api_token_refresh (refresh_token);
