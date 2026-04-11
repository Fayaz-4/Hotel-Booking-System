-- Clears ALL records from ALL tables in the `hotel_booking` schema.
-- WARNING: Destructive. Run only on local/dev.

USE hotel_booking;

SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE TABLE admin_profiles;
TRUNCATE TABLE chat_messages;
TRUNCATE TABLE payments;
TRUNCATE TABLE bookings;
TRUNCATE TABLE room_images;
TRUNCATE TABLE rooms;
TRUNCATE TABLE hotel_categories;
TRUNCATE TABLE hotels;
TRUNCATE TABLE user_preferences;
TRUNCATE TABLE password_reset_tokens;
TRUNCATE TABLE users;
TRUNCATE TABLE destinations;
TRUNCATE TABLE about_us;

SET FOREIGN_KEY_CHECKS = 1;
