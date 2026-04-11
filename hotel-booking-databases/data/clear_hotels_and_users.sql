-- Clears ALL hotels and users (and dependent data) from the `hotel_booking` database.
-- WARNING: Destructive. Run only on local/dev.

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
