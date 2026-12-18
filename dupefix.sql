USE carwash_db;
SET SQL_SAFE_UPDATES = 0;

-- 1. Point bookings at the first copy of each service
UPDATE bookings b
JOIN services old_s ON b.service_id = old_s.id
JOIN (SELECT name, MIN(id) AS keep_id FROM services GROUP BY name) k
  ON k.name = old_s.name
SET b.service_id = k.keep_id;

-- 2. Point bookings at the first copy of each bay
UPDATE bookings b
JOIN bays old_b ON b.bay_id = old_b.id
JOIN (SELECT name, MIN(id) AS keep_id FROM bays GROUP BY name) k
  ON k.name = old_b.name
SET b.bay_id = k.keep_id;

-- 3. Now the duplicates can be deleted
DELETE s1 FROM services s1
JOIN services s2 ON s1.name = s2.name AND s1.id > s2.id;

DELETE b1 FROM bays b1
JOIN bays b2 ON b1.name = b2.name AND b1.id > b2.id;

-- 4. Fix bay status so it matches the bookings
UPDATE bays SET status = 'FREE';
UPDATE bays SET status = 'BUSY'
WHERE id IN (SELECT bay_id FROM bookings WHERE status = 'IN_PROGRESS');

SET SQL_SAFE_UPDATES = 1;

SELECT * FROM services;
SELECT * FROM bays;