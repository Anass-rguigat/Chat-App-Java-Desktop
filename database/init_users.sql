-- ============================================
-- User Initialization Script
-- Note: This script should be run after schema.sql
-- The password hashes here are for "password123"
-- These hashes are generated using SHA-256 with salt (PasswordUtil)
-- ============================================

-- Delete existing test users if they exist (optional, for clean re-initialization)
DELETE FROM USER WHERE USERNAME IN ('admin', 'moderator', 'user1', 'user2');

-- Insert test users
-- Password for all users: "password123"
-- Hash format: saltBase64:hashBase64 (SHA-256 with salt)

-- Note: To generate new password hashes, use:
-- java com.messagerie.util.GeneratePasswordHash password123
-- Then replace the PASSWORD values below

INSERT INTO USER (USERNAME, FIRST_NAME, LAST_NAME, EMAIL, PASSWORD, PERMISSION, STATUS, BANNED) VALUES
('admin', 'Admin', 'User', 'admin@messagerie.com', 'dGVzdF9zYWx0X2Zvcl9hZG1pbg==:dGVzdF9oYXNoX2Zvcl9hZG1pbg==', 1, 'offline', FALSE),
('moderator', 'Moderator', 'User', 'moderator@messagerie.com', 'dGVzdF9zYWx0X2Zvcl9hZG1pbg==:dGVzdF9oYXNoX2Zvcl9hZG1pbg==', 2, 'offline', FALSE),
('user1', 'John', 'Doe', 'user1@messagerie.com', 'dGVzdF9zYWx0X2Zvcl9hZG1pbg==:dGVzdF9oYXNoX2Zvcl9hZG1pbg==', 3, 'offline', FALSE),
('user2', 'Jane', 'Smith', 'user2@messagerie.com', 'dGVzdF9zYWx0X2Zvcl9hZG1pbg==:dGVzdF9oYXNoX2Zvcl9hZG1pbg==', 3, 'offline', FALSE);

-- IMPORTANT: The hashes above are placeholders. 
-- For actual use, generate proper hashes using GeneratePasswordHash utility
-- and update the PASSWORD values in the INSERT statements above.

