-- Real-Time Chat Application Database Schema

-- Create database
CREATE DATABASE IF NOT EXISTS chatapp_db;
USE chatapp_db;

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_online BOOLEAN DEFAULT FALSE,
    last_seen TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    profile_picture VARCHAR(500),
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_is_online (is_online)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Messages table
CREATE TABLE IF NOT EXISTS messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sender_id BIGINT NOT NULL,
    receiver_id BIGINT,
    room_id VARCHAR(100),
    content TEXT,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    file_url VARCHAR(500),
    file_name VARCHAR(255),
    file_type VARCHAR(50),
    message_type VARCHAR(20) DEFAULT 'CHAT',
    is_read BOOLEAN DEFAULT FALSE,
    INDEX idx_sender_id (sender_id),
    INDEX idx_receiver_id (receiver_id),
    INDEX idx_room_id (room_id),
    INDEX idx_timestamp (timestamp),
    INDEX idx_sender_receiver (sender_id, receiver_id),
    FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (receiver_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Optional: Create a view for online users
CREATE OR REPLACE VIEW online_users AS
SELECT 
    id,
    username,
    email,
    is_online,
    last_seen,
    profile_picture
FROM users
WHERE is_online = TRUE;

-- Optional: Create a view for recent messages
CREATE OR REPLACE VIEW recent_messages AS
SELECT 
    m.id,
    m.content,
    m.timestamp,
    m.message_type,
    m.file_url,
    m.file_name,
    m.is_read,
    s.username AS sender_username,
    r.username AS receiver_username
FROM messages m
LEFT JOIN users s ON m.sender_id = s.id
LEFT JOIN users r ON m.receiver_id = r.id
ORDER BY m.timestamp DESC
LIMIT 100;

-- Sample data (optional - for testing)
-- INSERT INTO users (username, email, password, is_online) VALUES
-- ('john_doe', 'john@example.com', '$2a$10$...hashed_password...', TRUE),
-- ('jane_smith', 'jane@example.com', '$2a$10$...hashed_password...', FALSE),
-- ('bob_wilson', 'bob@example.com', '$2a$10$...hashed_password...', TRUE);
