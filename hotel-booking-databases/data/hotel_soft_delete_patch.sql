-- =============================================================================
-- Hotel soft delete patch (MySQL 8+)
-- - Adds is_deleted column on hotels
-- Safe to run multiple times.
-- =============================================================================

USE hotel_booking;

DROP PROCEDURE IF EXISTS add_column_if_missing;
DELIMITER $$
CREATE PROCEDURE add_column_if_missing(
    IN p_table_name VARCHAR(64),
    IN p_column_name VARCHAR(64),
    IN p_alter_sql TEXT
)
BEGIN
    DECLARE v_exists INT DEFAULT 0;

    SELECT COUNT(*)
      INTO v_exists
      FROM information_schema.columns
     WHERE table_schema = DATABASE()
       AND table_name = p_table_name
       AND column_name = p_column_name;

    IF v_exists = 0 THEN
        SET @ddl = p_alter_sql;
        PREPARE stmt FROM @ddl;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END$$
DELIMITER ;

CALL add_column_if_missing(
    'hotels',
    'is_deleted',
    'ALTER TABLE hotels ADD COLUMN is_deleted BIT(1) NOT NULL DEFAULT b''0'' AFTER is_active'
);

DROP PROCEDURE IF EXISTS add_column_if_missing;

