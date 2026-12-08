USE clubeventsdb;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS signups;
DROP TABLE IF EXISTS events;
DROP TABLE IF EXISTS app_users;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE app_users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL
);

CREATE TABLE events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    location VARCHAR(150) NOT NULL,
    max_seats INT NOT NULL,
    event_date DATE NOT NULL
);

CREATE TABLE signups (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id BIGINT NOT NULL,
    owner_id BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    guests INT NOT NULL,
    note VARCHAR(255),
    CONSTRAINT fk_signup_event FOREIGN KEY (event_id) REFERENCES events(id),
    CONSTRAINT fk_signup_owner FOREIGN KEY (owner_id) REFERENCES app_users(id)
);

-- Password for all 3 sample accounts is: password123
INSERT INTO app_users (id, username, password_hash, role) VALUES
(1, 'admin', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', 'ADMIN'),
(2, 'mina',  '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', 'USER'),
(3, 'omar',  '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', 'USER');

-- 4 Events (Event 2 has max_seats = 3 so it is full right after reset)
INSERT INTO events (id, title, location, max_seats, event_date) VALUES
(1, 'AI Coding Workshop',   'Room 301, Engineering Bldg', 30, '2026-12-20'),
(2, 'Welcome Coffee Mixer', 'Student Lounge 1F',           3, '2026-12-18'),
(3, 'Game Dev Night',       'Media Lab 204',              20, '2026-12-22'),
(4, 'Annual Tech Talk',     'Main Auditorium',            50, '2026-12-28');

-- 6 Signups (mina: 3, omar: 3). Event 2 has mina + 2 guests = 3/3 seats taken!
INSERT INTO signups (id, event_id, owner_id, created_at, guests, note) VALUES
(1, 2, 2, '2026-12-01 10:00:00', 2, 'Bringing two roommates'),
(2, 1, 2, '2026-12-01 10:05:00', 0, 'Excited for Spring AI'),
(3, 3, 2, '2026-12-01 10:10:00', 1, 'Unity beginner'),
(4, 1, 3, '2026-12-01 11:00:00', 1, 'Looking forward to it'),
(5, 3, 3, '2026-12-01 11:05:00', 0, NULL),
(6, 4, 3, '2026-12-01 11:10:00', 2, 'Front row seats please');