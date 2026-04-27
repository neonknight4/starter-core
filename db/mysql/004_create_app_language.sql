CREATE TABLE app_language (
    id BIGINT NOT NULL AUTO_INCREMENT,
    code VARCHAR(10) NOT NULL,
    display_name VARCHAR(60) NOT NULL,
    native_name VARCHAR(60) NOT NULL,
    active TINYINT(1) NOT NULL DEFAULT 1,
    display_order INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_app_language_code (code)
);
