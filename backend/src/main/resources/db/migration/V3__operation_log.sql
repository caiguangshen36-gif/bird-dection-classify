CREATE TABLE operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    operator_id BIGINT NOT NULL,
    operation VARCHAR(100) NOT NULL,
    target_type VARCHAR(50),
    target_id BIGINT,
    detail VARCHAR(500),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_operation_operator
        FOREIGN KEY (operator_id) REFERENCES sys_user(id),
    INDEX idx_operation_created (created_at),
    INDEX idx_operation_operator (operator_id)
);
