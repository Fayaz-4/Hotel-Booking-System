-- =============================================================================
-- Hotel Booking - single setup script (MySQL 8+)
-- =============================================================================
-- This file replaces: hotel_booking_safe.sql, hotel_booking_queries.sql,
-- clear_hotels_and_users.sql
--
-- Contains:
--   1) Database + schema (CREATE TABLE IF NOT EXISTS) - no DROP TABLE
--   2) Indexes (idempotent via INFORMATION_SCHEMA)
--   3) Optional default about_us row (idempotent)
--   4) Optional DATA RESET: TRUNCATE block (destructive) - run only when intended
--   5) Commented INSERT templates for users / hotels (BCrypt note below)
--
-- MySQL user / GRANT: do not commit real passwords. Create a local user in
-- Workbench or use:
--   CREATE USER 'hotel_user'@'localhost' IDENTIFIED BY 'your_secret';
--   GRANT ALL PRIVILEGES ON hotel_booking.* TO 'hotel_user'@'localhost';
--   FLUSH PRIVILEGES;
-- =============================================================================

-- -----------------------------------------------------------------------------
-- 1) Database
-- -----------------------------------------------------------------------------

CREATE DATABASE IF NOT EXISTS hotel_booking
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
use hotel_booking;
select * from users;
select * from hotels;
 


 

-- -----------------------------------------------------------------------------
-- 2) Schema (aligned with Spring JPA entities in hotel-booking-backend)
-- -----------------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(150) NULL,
    email VARCHAR(190) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    phone VARCHAR(20) NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT chk_users_role CHECK (role IN ('USER', 'ADMIN', 'SUPER_ADMIN'))
);

-- Enforce: only one SUPER_ADMIN user can exist (one-time registration).
-- MySQL doesn't support partial unique indexes, so we use triggers.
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

CREATE TABLE IF NOT EXISTS hotels (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    city VARCHAR(100) NOT NULL,
    address VARCHAR(255) NOT NULL,
    description TEXT NULL,
    rating DECIMAL(38, 2) NULL,
    base_price DECIMAL(10, 2) NULL,
    image_url VARCHAR(255) NULL,
    amenities TEXT NULL,
    admin_user_id BIGINT NULL,
    is_active BIT(1) NOT NULL DEFAULT b'1',
    is_deleted BIT(1) NOT NULL DEFAULT b'0',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_hotels PRIMARY KEY (id),
    CONSTRAINT fk_hotels_admin FOREIGN KEY (admin_user_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS hotel_categories (
    hotel_id BIGINT NOT NULL,
    categories VARCHAR(40) NOT NULL,
    CONSTRAINT pk_hotel_categories PRIMARY KEY (hotel_id, categories),
    CONSTRAINT fk_hotel_categories_hotel FOREIGN KEY (hotel_id) REFERENCES hotels(id) ON DELETE CASCADE,
    CONSTRAINT chk_hotel_categories_category CHECK (
        categories IN (
            'POPULAR',
            'EXPLORE_INDIA',
            'CULINARY_JOURNEYS',
            'HISTORICAL_EXPLORATION',
            'NATURE_RETREATS',
            'ROMANTIC_GETAWAYS',
            'CULTURAL_IMMERSIONS'
        )
    )
);

CREATE TABLE IF NOT EXISTS rooms (
    id BIGINT NOT NULL AUTO_INCREMENT,
    hotel_id BIGINT NOT NULL,
    room_number VARCHAR(20) NULL,
    room_type VARCHAR(20) NOT NULL,
    capacity INT NOT NULL,
    price_per_night DECIMAL(10, 2) NOT NULL,
    amenities TEXT NULL,
    is_active BIT(1) NOT NULL DEFAULT b'1',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_rooms PRIMARY KEY (id),
    CONSTRAINT fk_rooms_hotel FOREIGN KEY (hotel_id) REFERENCES hotels(id) ON DELETE CASCADE,
    CONSTRAINT chk_rooms_room_type CHECK (room_type IN ('SINGLE', 'DOUBLE', 'FAMILY', 'SUITE'))
);

CREATE TABLE IF NOT EXISTS room_images (
    id BIGINT NOT NULL AUTO_INCREMENT,
    room_id BIGINT NOT NULL,
    url VARCHAR(255) NOT NULL,
    is_primary BIT(1) NOT NULL DEFAULT b'0',
    CONSTRAINT pk_room_images PRIMARY KEY (id),
    CONSTRAINT fk_room_images_room FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS bookings (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    hotel_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    check_in_date DATE NOT NULL,
    check_out_date DATE NOT NULL,
    guests INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    check_in_status VARCHAR(20) NOT NULL DEFAULT 'NOT_CHECKED_IN',
    pre_check_in_time DATETIME(6) NULL,
    actual_check_in_time DATETIME(6) NULL,
    total_amount DECIMAL(10, 2) NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_bookings PRIMARY KEY (id),
    CONSTRAINT fk_bookings_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_bookings_hotel FOREIGN KEY (hotel_id) REFERENCES hotels(id),
    CONSTRAINT fk_bookings_room FOREIGN KEY (room_id) REFERENCES rooms(id),
    CONSTRAINT chk_bookings_status CHECK (status IN ('PENDING', 'CONFIRMED', 'CANCELLED', 'CHECKED_IN', 'COMPLETED')),
    CONSTRAINT chk_bookings_check_in_status CHECK (
        check_in_status IN ('NOT_CHECKED_IN', 'PRE_CHECKED_IN', 'CHECKED_IN')
    ),
    CONSTRAINT chk_bookings_dates CHECK (check_out_date > check_in_date)
);

CREATE TABLE IF NOT EXISTS payments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    booking_id BIGINT NOT NULL,
    provider VARCHAR(50) NOT NULL,
    order_id VARCHAR(255) NOT NULL,
    payment_id VARCHAR(255) NULL,
    signature VARCHAR(255) NULL,
    status VARCHAR(20) NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    platform_fee_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    admin_payout_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_payments PRIMARY KEY (id),
    CONSTRAINT uk_payments_order_id UNIQUE (order_id),
    CONSTRAINT fk_payments_booking FOREIGN KEY (booking_id) REFERENCES bookings(id),
    CONSTRAINT chk_payments_status CHECK (status IN ('CREATED', 'SUCCESS', 'FAILED'))
);

CREATE TABLE IF NOT EXISTS password_reset_tokens (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    token VARCHAR(255) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    used BIT(1) NOT NULL DEFAULT b'0',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_password_reset_tokens PRIMARY KEY (id),
    CONSTRAINT uk_password_reset_tokens_token UNIQUE (token),
    CONSTRAINT fk_password_reset_tokens_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS user_preferences (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    preferred_city VARCHAR(255) NULL,
    min_budget DECIMAL(10, 2) NULL,
    max_budget DECIMAL(10, 2) NULL,
    preferred_room_type VARCHAR(20) NULL,
    accessibility_needs TEXT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_user_preferences PRIMARY KEY (id),
    CONSTRAINT uk_user_preferences_user_id UNIQUE (user_id),
    CONSTRAINT fk_user_preferences_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT chk_user_preferences_room_type CHECK (
        preferred_room_type IS NULL OR preferred_room_type IN ('SINGLE', 'DOUBLE', 'FAMILY', 'SUITE')
    )
);

CREATE TABLE IF NOT EXISTS about_us (
    id BIGINT NOT NULL AUTO_INCREMENT,
    headline VARCHAR(255) NOT NULL,
    body TEXT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_about_us PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS destinations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    display_name VARCHAR(255) NOT NULL,
    city_search_name VARCHAR(255) NOT NULL,
    state VARCHAR(255) NULL,
    country_code VARCHAR(10) NOT NULL,
    image_url VARCHAR(255) NOT NULL,
    short_description TEXT NULL,
    category VARCHAR(40) NOT NULL,
    active BIT(1) NOT NULL DEFAULT b'1',
    sort_order INT NOT NULL DEFAULT 0,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_destinations PRIMARY KEY (id),
    CONSTRAINT chk_destinations_category CHECK (
        category IN (
            'POPULAR',
            'EXPLORE_INDIA',
            'CULINARY_JOURNEYS',
            'HISTORICAL_EXPLORATION',
            'NATURE_RETREATS',
            'ROMANTIC_GETAWAYS',
            'CULTURAL_IMMERSIONS'
        )
    )
);

CREATE TABLE IF NOT EXISTS chat_messages (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NULL,
    message TEXT NOT NULL,
    reply TEXT NOT NULL,
    context_booking_id BIGINT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_chat_messages PRIMARY KEY (id),
    CONSTRAINT fk_chat_messages_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
    CONSTRAINT fk_chat_messages_booking FOREIGN KEY (context_booking_id) REFERENCES bookings(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS admin_profiles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    display_name VARCHAR(150) NULL,
    contact_email VARCHAR(190) NULL,
    phone VARCHAR(20) NULL,
    department VARCHAR(80) NULL,
    access_level VARCHAR(20) NOT NULL DEFAULT 'ADMIN',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_admin_profiles PRIMARY KEY (id),
    CONSTRAINT uk_admin_profiles_user_id UNIQUE (user_id),
    CONSTRAINT fk_admin_profiles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT chk_admin_profiles_access_level CHECK (access_level IN ('ADMIN', 'SUPER_ADMIN'))
);

-- -----------------------------------------------------------------------------
-- 3) Indexes (idempotent)
-- -----------------------------------------------------------------------------

-- Note: MySQL does not support `CREATE INDEX IF NOT EXISTS`, so we use a helper
-- procedure that checks INFORMATION_SCHEMA and runs the DDL only when missing.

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
CALL create_index_if_missing(
    'password_reset_tokens',
    'idx_password_reset_tokens_user_id',
    'CREATE INDEX idx_password_reset_tokens_user_id ON password_reset_tokens(user_id)'
);
CALL create_index_if_missing(
    'password_reset_tokens',
    'idx_password_reset_tokens_expires_at',
    'CREATE INDEX idx_password_reset_tokens_expires_at ON password_reset_tokens(expires_at)'
);
CALL create_index_if_missing(
    'hotels',
    'idx_hotels_city_active',
    'CREATE INDEX idx_hotels_city_active ON hotels(city, is_active)'
);
CALL create_index_if_missing(
    'hotel_categories',
    'idx_hotel_categories_hotel_id',
    'CREATE INDEX idx_hotel_categories_hotel_id ON hotel_categories(hotel_id)'
);
CALL create_index_if_missing(
    'rooms',
    'idx_rooms_hotel_active',
    'CREATE INDEX idx_rooms_hotel_active ON rooms(hotel_id, is_active)'
);
CALL create_index_if_missing(
    'rooms',
    'idx_rooms_type',
    'CREATE INDEX idx_rooms_type ON rooms(room_type)'
);
CALL create_index_if_missing(
    'room_images',
    'idx_room_images_room_id',
    'CREATE INDEX idx_room_images_room_id ON room_images(room_id)'
);
CALL create_index_if_missing(
    'bookings',
    'idx_bookings_user_id',
    'CREATE INDEX idx_bookings_user_id ON bookings(user_id)'
);
CALL create_index_if_missing(
    'bookings',
    'idx_bookings_hotel_id',
    'CREATE INDEX idx_bookings_hotel_id ON bookings(hotel_id)'
);
CALL create_index_if_missing(
    'bookings',
    'idx_bookings_hotel_created_at',
    'CREATE INDEX idx_bookings_hotel_created_at ON bookings(hotel_id, created_at)'
);
CALL create_index_if_missing(
    'bookings',
    'idx_bookings_room_id',
    'CREATE INDEX idx_bookings_room_id ON bookings(room_id)'
);
CALL create_index_if_missing(
    'payments',
    'idx_payments_booking_id',
    'CREATE INDEX idx_payments_booking_id ON payments(booking_id)'
);
CALL create_index_if_missing(
    'chat_messages',
    'idx_chat_messages_user_id',
    'CREATE INDEX idx_chat_messages_user_id ON chat_messages(user_id)'
);
CALL create_index_if_missing(
    'chat_messages',
    'idx_chat_messages_booking_id',
    'CREATE INDEX idx_chat_messages_booking_id ON chat_messages(context_booking_id)'
);
CALL create_index_if_missing(
    'destinations',
    'idx_destinations_category',
    'CREATE INDEX idx_destinations_category ON destinations(category)'
);
CALL create_index_if_missing(
    'admin_profiles',
    'idx_admin_profiles_user_id',
    'CREATE INDEX idx_admin_profiles_user_id ON admin_profiles(user_id)'
);

DROP PROCEDURE IF EXISTS create_index_if_missing;

-- -----------------------------------------------------------------------------
-- 4) Default about_us (runs only if table is empty)
-- -----------------------------------------------------------------------------

INSERT INTO about_us (headline, body)
SELECT
    'About StayVibe',
    'StayVibe is a modern hotel booking experience designed for comfort, clarity, and trust.\n\nWe help you discover the right stay faster with a clean search flow and transparent pricing.\n\nOur goal is simple: make booking feel effortless, and make every stay feel memorable.'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM about_us LIMIT 1);

-- =============================================================================
-- 5) DATA RESET - DESTRUCTIVE (optional)
-- =============================================================================
-- Removes ALL users, hotels, bookings, payments, chat, etc.
-- Keeps: destinations, about_us (and schema).
-- Uncomment and run ONLY on dev/local after backup.
-- =============================================================================
/*
USE hotel_booking;

SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE TABLE chat_messages;
TRUNCATE TABLE payments;
TRUNCATE TABLE bookings;
TRUNCATE TABLE room_images;
TRUNCATE TABLE rooms;
TRUNCATE TABLE hotel_categories;
TRUNCATE TABLE hotels;
TRUNCATE TABLE user_preferences;
TRUNCATE TABLE password_reset_tokens;
TRUNCATE TABLE admin_profiles;
TRUNCATE TABLE users;

SET FOREIGN_KEY_CHECKS = 1;
*/

-- =============================================================================
-- 6) SEED TEMPLATES (commented) - customize and uncomment
-- =============================================================================
-- password_hash: Spring Security uses BCrypt (BCryptPasswordEncoder). Register
-- once via the app and copy password_hash from DB, or generate a hash offline.
-- Order: users (ADMIN) -> hotels.admin_user_id -> hotel_categories -> rooms -> room_images
-- =============================================================================
/*
-- Example admin user (replace password_hash with a real BCrypt string):
INSERT INTO users (name, email, password_hash, phone, role)
VALUES (
    'Demo Admin',
    'admin@example.com',
    '$2a$10$REPLACE_WITH_REAL_BCRYPT_HASH_FROM_APP_OR_TOOL',
    NULL,
    'ADMIN'
);
SET @admin_id = LAST_INSERT_ID();

INSERT INTO hotels (name, city, address, description, rating, base_price, image_url, amenities, admin_user_id, is_active)
VALUES (
    'Demo Hotel',
    'Chennai',
    '123 Example Road',
    'Seeded hotel for testing.',
    4.50,
    4500.00,
    'https://example.com/hotel.jpg',
    'WiFi, AC, Breakfast',
    @admin_id,
    b'1'
);
SET @hotel_id = LAST_INSERT_ID();

INSERT INTO hotel_categories (hotel_id, categories) VALUES (@hotel_id, 'POPULAR');

INSERT INTO rooms (hotel_id, room_number, room_type, capacity, price_per_night, amenities, is_active)
VALUES (@hotel_id, '101', 'DOUBLE', 2, 4500.00, 'AC, TV', b'1');
SET @room_id = LAST_INSERT_ID();

INSERT INTO room_images (room_id, url, is_primary) VALUES (@room_id, 'https://example.com/room.jpg', b'1');
*/
