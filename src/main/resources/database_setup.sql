-- ============================================
-- BUS BOOKING DATABASE SCHEMA — FULL VERSION
-- Run this in MySQL before starting the app
-- ============================================

CREATE DATABASE IF NOT EXISTS bus_booking;
USE bus_booking;

--BUS TABLE (+ departure_time, arrival_time, rating, amenities)
CREATE TABLE IF NOT EXISTS bus (
    bus_id INT AUTO_INCREMENT PRIMARY KEY,
    bus_name VARCHAR(100) NOT NULL,
    source VARCHAR(100) NOT NULL,
    destination VARCHAR(100) NOT NULL,
    available_seats INT DEFAULT 50,
    departure_time VARCHAR(10) DEFAULT '20:00',
    arrival_time VARCHAR(10) DEFAULT '08:00',
    rating DECIMAL(2,1) DEFAULT 4.2,
    rating_count INT DEFAULT 0,
    bus_image_url VARCHAR(255) DEFAULT NULL,
    amenities VARCHAR(500) DEFAULT 'AC,Charging Point,Blanket,Water Bottle'
);

-- BUS ROUTE STOPS TABLE
CREATE TABLE IF NOT EXISTS bus_route (
    route_id INT AUTO_INCREMENT PRIMARY KEY,
    bus_id INT NOT NULL,
    city_en VARCHAR(100) NOT NULL,
    city_hi VARCHAR(100),
    stop_order INT NOT NULL,
    FOREIGN KEY (bus_id) REFERENCES bus(bus_id) ON DELETE CASCADE
);

--  BUS SEAT TYPES TABLE
CREATE TABLE IF NOT EXISTS bus_seat_type (
    id INT AUTO_INCREMENT PRIMARY KEY,
    bus_id INT NOT NULL,
    seat_type ENUM('SLEEPER_AC', 'CHAIR_AC') NOT NULL,
    available_seats INT DEFAULT 25,
    base_fare DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (bus_id) REFERENCES bus(bus_id) ON DELETE CASCADE
);

--  BOOKING TABLE (+ status, wallet_used)
CREATE TABLE IF NOT EXISTS booking (
    booking_id INT AUTO_INCREMENT PRIMARY KEY,
    bus_id INT NOT NULL,
    pnr VARCHAR(50) UNIQUE NOT NULL,
    passenger_name VARCHAR(100) NOT NULL,
    contact_number VARCHAR(15) NOT NULL,
    email VARCHAR(100),
    from_city VARCHAR(100) NOT NULL,
    to_city VARCHAR(100) NOT NULL,
    travel_date DATE NOT NULL,
    seat_type ENUM('SLEEPER_AC', 'CHAIR_AC') NOT NULL,
    seats_booked INT NOT NULL,
    fare DECIMAL(10, 2) NOT NULL,
    status ENUM('CONFIRMED','CANCELLED') DEFAULT 'CONFIRMED',
    wallet_used DECIMAL(10,2) DEFAULT 0,
    booked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (bus_id) REFERENCES bus(bus_id)
);

--  SEAT MAP TABLE
CREATE TABLE IF NOT EXISTS bus_seat (
    seat_id INT AUTO_INCREMENT PRIMARY KEY,
    bus_id INT NOT NULL,
    seat_number VARCHAR(10) NOT NULL,
    seat_type ENUM('SLEEPER_AC', 'CHAIR_AC') NOT NULL,
    deck ENUM('LOWER','UPPER') DEFAULT 'LOWER',
    position ENUM('WINDOW','AISLE','MIDDLE') DEFAULT 'WINDOW',
    FOREIGN KEY (bus_id) REFERENCES bus(bus_id) ON DELETE CASCADE
);

--  BOOKED SEATS (date-wise)
CREATE TABLE IF NOT EXISTS booked_seat (
    id INT AUTO_INCREMENT PRIMARY KEY,
    bus_id INT NOT NULL,
    seat_number VARCHAR(10) NOT NULL,
    travel_date DATE NOT NULL,
    booking_id INT NOT NULL,
    FOREIGN KEY (bus_id) REFERENCES bus(bus_id),
    FOREIGN KEY (booking_id) REFERENCES booking(booking_id) ON DELETE CASCADE
);

--  BUS RATINGS TABLE
CREATE TABLE IF NOT EXISTS bus_rating (
    rating_id INT AUTO_INCREMENT PRIMARY KEY,
    bus_id INT NOT NULL,
    booking_id INT,
    passenger_name VARCHAR(100),
    rating INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    review TEXT,
    rated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (bus_id) REFERENCES bus(bus_id) ON DELETE CASCADE
);

-- 
 WALLET TABLE
CREATE TABLE IF NOT EXISTS wallet (
    wallet_id INT AUTO_INCREMENT PRIMARY KEY,
    mobile VARCHAR(15) UNIQUE NOT NULL,
    balance DECIMAL(10,2) DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

--  WALLET TRANSACTIONS
CREATE TABLE IF NOT EXISTS wallet_transaction (
    txn_id INT AUTO_INCREMENT PRIMARY KEY,
    mobile VARCHAR(15) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    type ENUM('CREDIT','DEBIT') NOT NULL,
    description VARCHAR(255),
    txn_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- REFERRAL TABLE
CREATE TABLE IF NOT EXISTS referral (
    referral_id INT AUTO_INCREMENT PRIMARY KEY,
    referrer_mobile VARCHAR(15) NOT NULL,
    referred_mobile VARCHAR(15) NOT NULL,
    referral_code VARCHAR(20) NOT NULL,
    reward_amount DECIMAL(10,2) DEFAULT 50,
    status ENUM('PENDING','COMPLETED') DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_referred (referred_mobile)
);

-- CANCELLATION POLICY TABLE
CREATE TABLE IF NOT EXISTS cancellation_policy (
    policy_id INT AUTO_INCREMENT PRIMARY KEY,
    hours_before_travel INT NOT NULL,
    refund_percent INT NOT NULL,
    description VARCHAR(255)
);

-- ============================================
-- SAMPLE DATA
-- ============================================

INSERT INTO bus (bus_name, source, destination, available_seats, departure_time, arrival_time, rating, rating_count) VALUES
('Punjab Express', 'Ludhiana', 'Darbhanga', 50, '18:30', '12:00', 4.2, 128),
('Delhi Patna Superfast', 'Delhi', 'Patna', 50, '21:00', '09:45', 4.5, 256),
('Lucknow Darbhanga Express', 'Lucknow', 'Darbhanga', 50, '20:00', '05:20', 4.0, 89);

INSERT INTO bus_route (bus_id, city_en, city_hi, stop_order) VALUES
(1, 'Ludhiana', 'लुधियाना', 1),(1, 'Sonipat', 'सोनीपत', 2),(1, 'Delhi', 'दिल्ली', 3),
(1, 'Lucknow', 'लखनऊ', 4),(1, 'Muzaffarpur', 'मुजफ्फरपुर', 5),(1, 'Darbhanga', 'दरभंगा', 6);

INSERT INTO bus_route (bus_id, city_en, city_hi, stop_order) VALUES
(2, 'Delhi', 'दिल्ली', 1),(2, 'Lucknow', 'लखनऊ', 2),
(2, 'Muzaffarpur', 'मुजफ्फरपुर', 3),(2, 'Patna', 'पटना', 4);

INSERT INTO bus_route (bus_id, city_en, city_hi, stop_order) VALUES
(3, 'Lucknow', 'लखनऊ', 1),(3, 'Muzaffarpur', 'मुजफ्फरपुर', 2),
(3, 'Jhanjharpur', 'झंझारपुर', 3),(3, 'Darbhanga', 'दरभंगा', 4);

INSERT INTO bus_seat_type (bus_id, seat_type, available_seats, base_fare) VALUES
(1, 'SLEEPER_AC', 25, 2000.00),(1, 'CHAIR_AC', 25, 1400.00),
(2, 'SLEEPER_AC', 25, 1500.00),(2, 'CHAIR_AC', 25, 1000.00),
(3, 'SLEEPER_AC', 25, 1200.00),(3, 'CHAIR_AC', 25, 800.00);

INSERT INTO bus (bus_id, bus_name, source, destination, available_seats, departure_time, arrival_time, rating, rating_count)
VALUES (4, 'Shri Balaji Bihar Express', 'Jaipur', 'Darbhanga', 40, '19:00', '11:30', 4.3, 67);

INSERT INTO bus_route (bus_id, city_en, city_hi, stop_order) VALUES
(4,'Jaipur','जयपुर',1),(4,'Agra','आगरा',2),(4,'Lucknow','लखनऊ',3),
(4,'Gorakhpur','गोरखपुर',4),(4,'Muzaffarpur','मुजफ्फरपुर',5),(4,'Darbhanga','दरभंगा',6);

INSERT INTO bus_seat_type (bus_id, seat_type, available_seats, base_fare) VALUES
(4, 'SLEEPER_AC', 20, 1900.00),(4, 'CHAIR_AC', 20, 1300.00);

INSERT INTO bus (bus_id, bus_name, source, destination, available_seats, departure_time, arrival_time, rating, rating_count)
VALUES (5, 'Aanand Yatra Bihar Express', 'Ludhiana', 'Samastipur', 44, '17:00', '13:30', 4.1, 45);

INSERT INTO bus_route (bus_id, city_en, city_hi, stop_order) VALUES
(5,'Ludhiana','लुधियाना',1),(5,'Kurukshetra','कुरुक्षेत्र',2),(5,'Panipat','पानीपत',3),
(5,'Sonipat','सोनीपत',4),(5,'Delhi','दिल्ली',5),(5,'Lucknow','लखनऊ',6),
(5,'Gorakhpur','गोरखपुर',7),(5,'Muzaffarpur','मुजफ्फरपुर',8),
(5,'Darbhanga','दरभंगा',9),(5,'Samastipur','समस्तीपुर',10);

INSERT INTO bus_seat_type (bus_id, seat_type, available_seats, base_fare) VALUES
(5, 'SLEEPER_AC', 22, 2100.00),(5, 'CHAIR_AC', 22, 1450.00);

-- Cancellation Policy
INSERT INTO cancellation_policy (hours_before_travel, refund_percent, description) VALUES
(48, 90, 'Cancel 48+ hours before travel — 90% refund'),
(24, 75, 'Cancel 24-48 hours before travel — 75% refund'),
(12, 50, 'Cancel 12-24 hours before travel — 50% refund'),
(4,  25, 'Cancel 4-12 hours before travel — 25% refund'),
(0,   0, 'Cancel less than 4 hours before travel — No refund');

-- Sample Bus Ratings
INSERT INTO bus_rating (bus_id, passenger_name, rating, review) VALUES
(1, 'Ramesh Kumar', 5, 'Bahut achha bus tha, on time aaya!'),
(1, 'Sunita Devi', 4, 'Clean bus, driver professional tha'),
(2, 'Amit Singh', 5, 'Best journey, highly recommended'),
(2, 'Priya Sharma', 4, 'Good service, comfortable seats');

-- ============================================
-- BUS 6: Shri Balaji Bihar Express (Real Route from Banner)
-- Jaipur → Bihar via Agra, Lucknow, Gorakhpur
-- ============================================
INSERT INTO bus (bus_id, bus_name, source, destination, available_seats, departure_time, arrival_time, rating, rating_count, amenities)
VALUES (6, 'Shri Balaji Bihar Express', 'Jaipur', 'Muzaffarpur', 44, '16:00', '10:00', 4.3, 112, 'AC,Charging Point,Blanket,Water Bottle,Paytm/GPay Accepted');

INSERT INTO bus_route (bus_id, city_en, city_hi, stop_order) VALUES
(6, 'Jaipur',        'जयपुर',        1),
(6, 'Agra',          'आगरा',         2),
(6, 'Lucknow',       'लखनऊ',         3),
(6, 'Gorakhpur',     'गोरखपुर',      4),
(6, 'Kushinagar',    'कुशीनगर',      5),
(6, 'Gopalganj',     'गोपालगंज',     6),
(6, 'Muzaffarpur',   'मुजफ्फरपुर',   7),
(6, 'Darbhanga',     'दरभंगा',       8),
(6, 'Samastipur',    'समस्तीपुर',    9),
(6, 'Jhanjharpur',   'झंझारपुर',     10),
(6, 'Phulparas',     'फुलपरास',      11),
(6, 'Sitamarhi',     'सीतामढ़ी',     12),
(6, 'Sheohar',       'शिवहर',        13),
(6, 'Farbisganj',    'फारबिसगंज',    14);

INSERT INTO bus_seat_type (bus_id, seat_type, available_seats, base_fare) VALUES
(6, 'SLEEPER_AC', 22, 1900.00),
(6, 'CHAIR_AC',   22, 1300.00);

-- ============================================
-- BUS 7: Aanand Yatra Bihar Express (Real Route from Banner)
-- Ludhiana → Samastipur via Punjab, Delhi, UP, Bihar
-- ============================================
INSERT INTO bus (bus_id, bus_name, source, destination, available_seats, departure_time, arrival_time, rating, rating_count, amenities)
VALUES (7, 'Aanand Yatra Bihar Express', 'Ludhiana', 'Samastipur', 50, '17:00', '14:00', 4.1, 87, 'Fully AC,2x2 Seats,Sleeper Double,Charging Point');

INSERT INTO bus_route (bus_id, city_en, city_hi, stop_order) VALUES
(7, 'Ludhiana',      'लुधियाना',      1),
(7, 'Sherpur',       'शेरपुर',        2),
(7, 'Dhandari',      'ढंडारी',        3),
(7, 'Kurukshetra',   'कुरुक्षेत्र',   4),
(7, 'Karnal',        'करनाल',         5),
(7, 'Panipat',       'पानीपत',        6),
(7, 'Sonipat',       'सोनीपत',        7),
(7, 'Delhi',         'दिल्ली',        8),
(7, 'Noida',         'नोएडा',         9),
(7, 'Lucknow',       'लखनऊ',          10),
(7, 'Ayodhya',       'अयोध्या',       11),
(7, 'Gorakhpur',     'गोरखपुर',       12),
(7, 'Gopalganj',     'गोपालगंज',      13),
(7, 'Chhapra',       'छपरा',          14),
(7, 'Muzaffarpur',   'मुजफ्फरपुर',    15),
(7, 'Darbhanga',     'दरभंगा',        16),
(7, 'Jhanjharpur',   'झंझारपुर',      17),
(7, 'Madhubani',     'मधुबनी',        18),
(7, 'Samastipur',    'समस्तीपुर',     19);

INSERT INTO bus_seat_type (bus_id, seat_type, available_seats, base_fare) VALUES
(7, 'SLEEPER_AC', 25, 2200.00),
(7, 'CHAIR_AC',   25, 1500.00);

-- Seat map for Bus 6
INSERT INTO bus_seat (bus_id, seat_number, seat_type, deck, position) VALUES
(6,'L1','SLEEPER_AC','LOWER','WINDOW'),(6,'L2','SLEEPER_AC','LOWER','AISLE'),
(6,'L3','SLEEPER_AC','LOWER','WINDOW'),(6,'L4','SLEEPER_AC','LOWER','AISLE'),
(6,'L5','SLEEPER_AC','LOWER','WINDOW'),(6,'L6','SLEEPER_AC','LOWER','AISLE'),
(6,'L7','SLEEPER_AC','LOWER','WINDOW'),(6,'L8','SLEEPER_AC','LOWER','AISLE'),
(6,'L9','SLEEPER_AC','LOWER','WINDOW'),(6,'L10','SLEEPER_AC','LOWER','AISLE'),
(6,'L11','SLEEPER_AC','LOWER','WINDOW'),(6,'L12','SLEEPER_AC','LOWER','AISLE'),
(6,'U1','SLEEPER_AC','UPPER','WINDOW'),(6,'U2','SLEEPER_AC','UPPER','AISLE'),
(6,'U3','SLEEPER_AC','UPPER','WINDOW'),(6,'U4','SLEEPER_AC','UPPER','AISLE'),
(6,'U5','SLEEPER_AC','UPPER','WINDOW'),(6,'U6','SLEEPER_AC','UPPER','AISLE'),
(6,'U7','SLEEPER_AC','UPPER','WINDOW'),(6,'U8','SLEEPER_AC','UPPER','AISLE'),
(6,'U9','SLEEPER_AC','UPPER','WINDOW'),(6,'U10','SLEEPER_AC','UPPER','AISLE'),
(6,'C1','CHAIR_AC','LOWER','WINDOW'),(6,'C2','CHAIR_AC','LOWER','AISLE'),
(6,'C3','CHAIR_AC','LOWER','WINDOW'),(6,'C4','CHAIR_AC','LOWER','AISLE'),
(6,'C5','CHAIR_AC','LOWER','WINDOW'),(6,'C6','CHAIR_AC','LOWER','AISLE'),
(6,'C7','CHAIR_AC','LOWER','WINDOW'),(6,'C8','CHAIR_AC','LOWER','AISLE'),
(6,'C9','CHAIR_AC','LOWER','WINDOW'),(6,'C10','CHAIR_AC','LOWER','AISLE'),
(6,'C11','CHAIR_AC','LOWER','WINDOW'),(6,'C12','CHAIR_AC','LOWER','AISLE');

-- Seat map for Bus 7
INSERT INTO bus_seat (bus_id, seat_number, seat_type, deck, position) VALUES
(7,'L1','SLEEPER_AC','LOWER','WINDOW'),(7,'L2','SLEEPER_AC','LOWER','AISLE'),
(7,'L3','SLEEPER_AC','LOWER','WINDOW'),(7,'L4','SLEEPER_AC','LOWER','AISLE'),
(7,'L5','SLEEPER_AC','LOWER','WINDOW'),(7,'L6','SLEEPER_AC','LOWER','AISLE'),
(7,'L7','SLEEPER_AC','LOWER','WINDOW'),(7,'L8','SLEEPER_AC','LOWER','AISLE'),
(7,'L9','SLEEPER_AC','LOWER','WINDOW'),(7,'L10','SLEEPER_AC','LOWER','AISLE'),
(7,'L11','SLEEPER_AC','LOWER','WINDOW'),(7,'L12','SLEEPER_AC','LOWER','AISLE'),
(7,'U1','SLEEPER_AC','UPPER','WINDOW'),(7,'U2','SLEEPER_AC','UPPER','AISLE'),
(7,'U3','SLEEPER_AC','UPPER','WINDOW'),(7,'U4','SLEEPER_AC','UPPER','AISLE'),
(7,'U5','SLEEPER_AC','UPPER','WINDOW'),(7,'U6','SLEEPER_AC','UPPER','AISLE'),
(7,'U7','SLEEPER_AC','UPPER','WINDOW'),(7,'U8','SLEEPER_AC','UPPER','AISLE'),
(7,'U9','SLEEPER_AC','UPPER','WINDOW'),(7,'U10','SLEEPER_AC','UPPER','AISLE'),
(7,'U11','SLEEPER_AC','UPPER','WINDOW'),(7,'U12','SLEEPER_AC','UPPER','AISLE'),
(7,'C1','CHAIR_AC','LOWER','WINDOW'),(7,'C2','CHAIR_AC','LOWER','AISLE'),
(7,'C3','CHAIR_AC','LOWER','WINDOW'),(7,'C4','CHAIR_AC','LOWER','AISLE'),
(7,'C5','CHAIR_AC','LOWER','WINDOW'),(7,'C6','CHAIR_AC','LOWER','AISLE'),
(7,'C7','CHAIR_AC','LOWER','WINDOW'),(7,'C8','CHAIR_AC','LOWER','AISLE'),
(7,'C9','CHAIR_AC','LOWER','WINDOW'),(7,'C10','CHAIR_AC','LOWER','AISLE'),
(7,'C11','CHAIR_AC','LOWER','WINDOW'),(7,'C12','CHAIR_AC','LOWER','AISLE'),
(7,'C13','CHAIR_AC','LOWER','WINDOW'),(7,'C14','CHAIR_AC','LOWER','AISLE');

-- ============================================
-- VERIFY
-- ============================================
SELECT b.bus_id, b.bus_name, b.departure_time, b.arrival_time, b.rating,
       GROUP_CONCAT(r.city_en ORDER BY r.stop_order SEPARATOR ' → ') AS route
FROM bus b
JOIN bus_route r ON b.bus_id = r.bus_id
GROUP BY b.bus_id;