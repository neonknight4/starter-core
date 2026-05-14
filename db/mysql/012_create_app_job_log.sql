CREATE TABLE IF NOT EXISTS app_job_log (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    job_name    VARCHAR(100) NOT NULL,
    started_at  DATETIME     NOT NULL,
    finished_at DATETIME,
    status      ENUM('RUNNING', 'SUCCESS', 'FAILED') NOT NULL DEFAULT 'RUNNING',
    details     TEXT,
    PRIMARY KEY (id)
);
