-- =============================================================================
-- Super Admin auth patch (MySQL 8+)
-- - Adds/refreshes triggers enforcing only one SUPER_ADMIN user
-- - Adds idx_users_role index if missing
-- Safe to run multiple times.
-- =============================================================================

USE hotel_booking;

-- Index helper (idempotent)
DROP PROCEDURE IF EXISTS create_index_if_missing;
DELIMITER $$
CREATE PROCEDURE create_index_if_missing(
    IN p_table_name VARCHAR(64),
    IN p_index_name VARCHAR(64),
    IN p_create_sql TEXT
)
BEGIN
    DECLARE v_exists INT DEFAULT 0;

    SELECT COUNT(*)
    INTO v_exists
    FROM information_schema.statistics
    WHERE table_schema = DATABASE()
      AND table_name = p_table_name
      AND index_name = p_index_name;

    IF v_exists = 0 THEN
        SET @ddl = p_create_sql;
        PREPARE stmt FROM @ddl;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END$$
DELIMITER ;

CALL create_index_if_missing(
    'users',
    'idx_users_role',
    'CREATE INDEX idx_users_role ON users(role)'
);

DROP PROCEDURE IF EXISTS create_index_if_missing;

-- Enforce: only one SUPER_ADMIN user can exist (one-time registration).
DROP TRIGGER IF EXISTS trg_users_single_super_admin_insert;
DROP TRIGGER IF EXISTS trg_users_single_super_admin_update;
DELIMITER $$
CREATE TRIGGER trg_users_single_super_admin_insert
BEFORE INSERT ON users
FOR EACH ROW
BEGIN
    IF NEW.role = 'SUPER_ADMIN'
       AND (SELECT COUNT(*) FROM users WHERE role = 'SUPER_ADMIN') > 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Only one SUPER_ADMIN is allowed';
    END IF;
END$$

CREATE TRIGGER trg_users_single_super_admin_update
BEFORE UPDATE ON users
FOR EACH ROW
BEGIN
    IF NEW.role = 'SUPER_ADMIN'
       AND OLD.role <> 'SUPER_ADMIN'
       AND (SELECT COUNT(*) FROM users WHERE role = 'SUPER_ADMIN') > 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Only one SUPER_ADMIN is allowed';
    END IF;
END$$
DELIMITER ;

