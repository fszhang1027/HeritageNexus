CREATE TABLE IF NOT EXISTS operation_log (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    admin_id BIGINT NOT NULL,
    username VARCHAR(255) NOT NULL,
    module VARCHAR(64) NOT NULL,
    action VARCHAR(64) NOT NULL,
    success BOOLEAN NOT NULL,
    duration_ms BIGINT NOT NULL,
    created_at DATETIME NOT NULL,
    INDEX idx_operation_module (module, id),
    INDEX idx_operation_admin (admin_id, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
