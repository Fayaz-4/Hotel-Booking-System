-- =============================================================================
-- Platform fee patch (MySQL 8+)
-- - Adds platform_fee_amount + admin_payout_amount columns to payments table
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
    'payments',
    'platform_fee_amount',
    'ALTER TABLE payments ADD COLUMN platform_fee_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00 AFTER amount'
);

CALL add_column_if_missing(
    'payments',
    'admin_payout_amount',
    'ALTER TABLE payments ADD COLUMN admin_payout_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00 AFTER platform_fee_amount'
);

-- Backfill for existing successful payments (idempotent if already computed).
UPDATE payments
   SET platform_fee_amount = ROUND(amount * 0.05, 2),
       admin_payout_amount = ROUND(amount - ROUND(amount * 0.05, 2), 2)
 WHERE status = 'SUCCESS'
   AND amount IS NOT NULL
   AND (platform_fee_amount = 0.00 OR admin_payout_amount = 0.00);

DROP PROCEDURE IF EXISTS add_column_if_missing;
