CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    credentials_version INT NOT NULL DEFAULT 1,
    nickname VARCHAR(50),
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    last_login_at DATETIME(6),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6)
);

CREATE TABLE species (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    class_id INT NOT NULL UNIQUE,
    chinese_name VARCHAR(100) NOT NULL,
    english_name VARCHAR(100),
    scientific_name VARCHAR(150),
    description TEXT,
    distribution TEXT,
    example_image VARCHAR(500),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6)
);

CREATE TABLE recognition_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    original_name VARCHAR(255) NOT NULL,
    stored_path VARCHAR(500) NOT NULL,
    file_size BIGINT,
    status VARCHAR(20) NOT NULL,
    detection_count INT NOT NULL DEFAULT 0,
    inference_time_ms BIGINT,
    model_version VARCHAR(50),
    error_message VARCHAR(500),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_recognition_user
        FOREIGN KEY (user_id) REFERENCES sys_user(id),
    INDEX idx_recognition_user_created (user_id, created_at),
    INDEX idx_recognition_status (status)
);

CREATE TABLE detection_result (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    recognition_record_id BIGINT NOT NULL,
    class_id INT NOT NULL,
    species_name VARCHAR(100) NOT NULL,
    confidence DECIMAL(7, 6) NOT NULL,
    x1 DECIMAL(12, 4) NOT NULL,
    y1 DECIMAL(12, 4) NOT NULL,
    x2 DECIMAL(12, 4) NOT NULL,
    y2 DECIMAL(12, 4) NOT NULL,
    CONSTRAINT fk_detection_record
        FOREIGN KEY (recognition_record_id) REFERENCES recognition_record(id)
        ON DELETE CASCADE,
    INDEX idx_detection_record (recognition_record_id),
    INDEX idx_detection_class (class_id)
);
