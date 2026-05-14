-- starter-core schema.sql
-- Collapsed from 001–012 migration files. Run once on fresh database.
-- Order matters: app_user must exist before FK tables.

CREATE TABLE app_user (
    id                    BIGINT       NOT NULL AUTO_INCREMENT,
    email                 VARCHAR(120) NOT NULL,
    password_hash         VARCHAR(255) NOT NULL,
    full_name             VARCHAR(120) NOT NULL,
    role                  VARCHAR(32)  NOT NULL,
    active                TINYINT(1)   NOT NULL DEFAULT 1,
    must_change_password  TINYINT(1)   NOT NULL DEFAULT 0,
    activated_at          TIMESTAMP    NULL,
    password_changed_at   TIMESTAMP    NULL,
    email_token           VARCHAR(64)  NULL,
    email_token_expires_at TIMESTAMP   NULL,
    failed_login_attempts INT          NOT NULL DEFAULT 0,
    locked_until          TIMESTAMP    NULL DEFAULT NULL,
    created_at            TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_app_user_email (email),
    UNIQUE KEY uq_email_token (email_token)
);

CREATE TABLE user_avatar (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    user_id       BIGINT       NOT NULL,
    file_path     VARCHAR(512) NOT NULL,
    original_name VARCHAR(255) NOT NULL,
    mime_type     VARCHAR(64)  NOT NULL,
    file_size     BIGINT       NOT NULL,
    uploaded_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_avatar_user_id (user_id),
    CONSTRAINT fk_user_avatar_user FOREIGN KEY (user_id) REFERENCES app_user (id) ON DELETE CASCADE
);

CREATE TABLE app_language (
    id            BIGINT      NOT NULL AUTO_INCREMENT,
    code          VARCHAR(10) NOT NULL,
    display_name  VARCHAR(60) NOT NULL,
    native_name   VARCHAR(60) NOT NULL,
    active        TINYINT(1)  NOT NULL DEFAULT 1,
    display_order INT         NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_app_language_code (code)
);

CREATE TABLE app_audit_log (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    event_type     VARCHAR(50)  NOT NULL,
    actor_id       BIGINT       NULL,
    target_user_id BIGINT       NULL,
    ip_address     VARCHAR(45)  NULL,
    details        VARCHAR(512) NULL,
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_aal_event_type (event_type),
    INDEX idx_aal_actor_id (actor_id),
    INDEX idx_aal_created_at (created_at)
);

CREATE TABLE api_token (
    id                BIGINT      NOT NULL AUTO_INCREMENT,
    user_id           BIGINT      NOT NULL,
    token             VARCHAR(64) NOT NULL,
    refresh_token     VARCHAR(64) NULL,
    expires_at        TIMESTAMP   NOT NULL,
    refresh_expires_at TIMESTAMP  NULL,
    created_at        TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uq_api_token_token (token),
    UNIQUE KEY uq_api_token_refresh (refresh_token),
    CONSTRAINT fk_api_token_user FOREIGN KEY (user_id) REFERENCES app_user (id) ON DELETE CASCADE
);

CREATE TABLE app_setting (
    setting_key   VARCHAR(100) NOT NULL,
    setting_value TEXT,
    updated_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (setting_key)
);

CREATE TABLE app_job_log (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    job_name    VARCHAR(100) NOT NULL,
    started_at  DATETIME    NOT NULL,
    finished_at DATETIME,
    status      ENUM('RUNNING', 'SUCCESS', 'FAILED') NOT NULL DEFAULT 'RUNNING',
    details     TEXT,
    PRIMARY KEY (id)
);
