CREATE DATABASE IF NOT EXISTS clubeventsdb
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'clubeventsapp'@'localhost' IDENTIFIED BY 'clubevents1234';
GRANT ALL PRIVILEGES ON clubeventsdb.* TO 'clubeventsapp'@'localhost';
FLUSH PRIVILEGES;