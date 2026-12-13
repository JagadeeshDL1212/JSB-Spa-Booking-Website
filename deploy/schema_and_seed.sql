-- J's Spa Booking System: tables + starting data for the online (cloud) MySQL database
CREATE DATABASE IF NOT EXISTS spa_wellness_db;
USE spa_wellness_db;

CREATE TABLE IF NOT EXISTS clients (
    client_id     INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    phone         VARCHAR(15)  NOT NULL,
    email         VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    gender        VARCHAR(20),
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS therapies (
    therapy_id       INT AUTO_INCREMENT PRIMARY KEY,
    therapy_name     VARCHAR(100) NOT NULL,
    description      TEXT,
    duration_minutes INT NOT NULL,
    price            DECIMAL(10,2) NOT NULL,
    is_active        BOOLEAN DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS therapists (
    therapist_id   INT AUTO_INCREMENT PRIMARY KEY,
    name           VARCHAR(100) NOT NULL,
    specialization VARCHAR(120),
    phone          VARCHAR(15),
    email          VARCHAR(120),
    is_active      BOOLEAN DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS slots (
    slot_id      INT AUTO_INCREMENT PRIMARY KEY,
    therapist_id INT NOT NULL,
    slot_date    DATE NOT NULL,
    start_time   TIME NOT NULL,
    end_time     TIME NOT NULL,
    status       ENUM('AVAILABLE','BOOKED','BLOCKED') DEFAULT 'AVAILABLE',
    CONSTRAINT fk_slots_therapist
        FOREIGN KEY (therapist_id) REFERENCES therapists(therapist_id),
    UNIQUE KEY uq_therapist_slot (therapist_id, slot_date, start_time)
);

CREATE TABLE IF NOT EXISTS bookings (
    booking_id   INT AUTO_INCREMENT PRIMARY KEY,
    client_id    INT NOT NULL,
    therapy_id   INT NOT NULL,
    slot_id      INT NOT NULL,
    booking_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status       ENUM('CONFIRMED','CANCELLED','COMPLETED') DEFAULT 'CONFIRMED',
    booked_price DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_bookings_client  FOREIGN KEY (client_id)  REFERENCES clients(client_id),
    CONSTRAINT fk_bookings_therapy FOREIGN KEY (therapy_id) REFERENCES therapies(therapy_id),
    CONSTRAINT fk_bookings_slot    FOREIGN KEY (slot_id)    REFERENCES slots(slot_id)
);

-- Starting data (therapist IDs 1 to 5 are used by the slot generator)
INSERT INTO therapies (therapy_id, therapy_name, description, duration_minutes, price, is_active) VALUES
 (1, 'Swedish Massage',      'Relaxing full body massage.',        60, 1500.00, TRUE),
 (2, 'Aromatherapy',         'Essential oil relaxation therapy.',  45, 1200.00, TRUE),
 (3, 'Deep Tissue Massage',  'Muscle tension relief therapy.',     60, 1800.00, TRUE),
 (4, 'Hot Stone Therapy',    'Relaxation using heated stones.',    75, 2000.00, TRUE),
 (5, 'Foot Reflexology',     'Foot pressure point therapy.',       30,  800.00, TRUE);

INSERT INTO therapists (therapist_id, name, specialization, is_active) VALUES
 (1, 'Arun Kumar',   'Swedish Massage',     TRUE),
 (2, 'Priya Sharma', 'Aromatherapy',        TRUE),
 (3, 'Karthik Raj',  'Deep Tissue Massage', TRUE),
 (4, 'Divya R',      'Hot Stone Therapy',   TRUE),
 (5, 'Meena S',      'Foot Reflexology',    TRUE);

SELECT * FROM therapies;
SELECT * FROM therapists;
