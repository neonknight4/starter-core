CREATE TABLE app_audit_log (
    id BIGINT NOT NULL AUTO_INCREMENT,
    event_type VARCHAR(50) NOT NULL,
    actor_id BIGINT NULL,
    target_user_id BIGINT NULL,
    ip_address VARCHAR(45) NULL,
    details VARCHAR(512) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_aal_event_type (event_type),
    INDEX idx_aal_actor_id (actor_id),
    INDEX idx_aal_created_at (created_at)
);
