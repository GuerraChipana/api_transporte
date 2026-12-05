-- Ejecutar una sola vez en la base de datos de Transporte TAI.
-- No altera user_sistemas: crea una tabla independiente vinculada a id_user (INT).
CREATE TABLE
    IF NOT EXISTS user_sessions (
        session_id CHAR(36) NOT NULL,
        user_id INT NOT NULL,
        device_name VARCHAR(120) NULL,
        device_type VARCHAR(30) NULL,
        browser VARCHAR(80) NULL,
        operating_system VARCHAR(80) NULL,
        ip_address VARCHAR(45) NULL,
        user_agent VARCHAR(500) NULL,
        created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
        last_seen_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
        expires_at DATETIME NOT NULL,
        revoked_at DATETIME NULL,
        PRIMARY KEY (session_id),
        INDEX idx_user_sessions_user (user_id),
        INDEX idx_user_sessions_expires (expires_at),
        CONSTRAINT fk_user_sessions_user FOREIGN KEY (user_id) REFERENCES user_sistemas (id_user) ON UPDATE CASCADE ON DELETE CASCADE
    ) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci;

CREATE TABLE
    `user_two_factor_backup_codes` (
        `id` bigint (20) NOT NULL AUTO_INCREMENT,
        `id_user` int (11) NOT NULL,
        `codigo_hash` char(64) NOT NULL,
        `usado_en` datetime DEFAULT NULL,
        `fecha_creacion` datetime NOT NULL DEFAULT current_timestamp(),
        PRIMARY KEY (`id`),
        UNIQUE KEY `uq_2fa_backup_codigo_hash` (`codigo_hash`),
        KEY `idx_2fa_backup_user` (`id_user`),
        CONSTRAINT `fk_2fa_backup_usuario` FOREIGN KEY (`id_user`) REFERENCES `user_sistemas` (`id_user`) ON DELETE CASCADE ON UPDATE CASCADE
    ) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci;