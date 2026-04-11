-- Removes "Seed Hotel 01" .. "Seed Hotel 40" from the `hotels` table
-- and cleans up dependent rows (bookings/payments/rooms/images/etc).
-- Safe to run multiple times (will just delete 0 rows if none exist).
--
-- WARNING: Destructive. Run only on the intended database.

USE hotel_booking;

-- Collect target hotel IDs
DROP TEMPORARY TABLE IF EXISTS tmp_seed_hotels;
CREATE TEMPORARY TABLE tmp_seed_hotels (
    id BIGINT PRIMARY KEY
);

INSERT INTO tmp_seed_hotels (id)
SELECT id
FROM hotels
WHERE name REGEXP '^Seed Hotel (0[1-9]|[12][0-9]|3[0-9]|40)$';

-- Delete dependents (order matters because of foreign keys)
DELETE cm
FROM chat_messages cm
JOIN bookings b ON b.id = cm.context_booking_id
JOIN tmp_seed_hotels t ON t.id = b.hotel_id;

DELETE p
FROM payments p
JOIN bookings b ON b.id = p.booking_id
JOIN tmp_seed_hotels t ON t.id = b.hotel_id;

DELETE b
FROM bookings b
JOIN tmp_seed_hotels t ON t.id = b.hotel_id;

DELETE ri
FROM room_images ri
JOIN rooms rm ON rm.id = ri.room_id
JOIN tmp_seed_hotels t ON t.id = rm.hotel_id;

DELETE rm
FROM rooms rm
JOIN tmp_seed_hotels t ON t.id = rm.hotel_id;

DELETE hc
FROM hotel_categories hc
JOIN tmp_seed_hotels t ON t.id = hc.hotel_id;

DELETE h
FROM hotels h
JOIN tmp_seed_hotels t ON t.id = h.id;

DROP TEMPORARY TABLE IF EXISTS tmp_seed_hotels;
