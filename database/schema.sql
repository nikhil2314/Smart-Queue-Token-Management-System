CREATE DATABASE IF NOT EXISTS smart_queue_db;
USE smart_queue_db;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(120) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    email VARCHAR(150) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_users_phone UNIQUE (phone_number),
    CONSTRAINT uk_users_email UNIQUE (email),
    INDEX idx_users_phone (phone_number),
    INDEX idx_users_email (email)
);

CREATE TABLE IF NOT EXISTS queues (
    id BIGINT NOT NULL AUTO_INCREMENT,
    code VARCHAR(50) NOT NULL,
    display_name VARCHAR(120) NOT NULL,
    average_service_time_minutes INT NOT NULL,
    next_queue_number INT NOT NULL DEFAULT 1,
    current_serving_number INT NOT NULL DEFAULT 0,
    version BIGINT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_queues_code UNIQUE (code),
    INDEX idx_queues_code (code)
);

CREATE TABLE IF NOT EXISTS tokens (
    id BIGINT NOT NULL AUTO_INCREMENT,
    token_id VARCHAR(50) NOT NULL,
    queue_number INT NOT NULL,
    priority VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    estimated_wait_minutes INT NOT NULL,
    created_at DATETIME NOT NULL,
    called_at DATETIME NULL,
    completed_at DATETIME NULL,
    user_id BIGINT NOT NULL,
    queue_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_tokens_token_id UNIQUE (token_id),
    CONSTRAINT uk_tokens_queue_number UNIQUE (queue_id, queue_number),
    CONSTRAINT fk_tokens_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_tokens_queue FOREIGN KEY (queue_id) REFERENCES queues (id),
    INDEX idx_tokens_token_id (token_id),
    INDEX idx_tokens_queue_status_priority (queue_id, status, priority, created_at),
    INDEX idx_tokens_user (user_id)
);
