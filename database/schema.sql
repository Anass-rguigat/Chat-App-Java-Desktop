-- ============================================
-- Database Schema for Instant Messaging Application
-- ============================================

CREATE DATABASE IF NOT EXISTS messagerie_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE messagerie_db;

-- ============================================
-- USER Table
-- ============================================
CREATE TABLE IF NOT EXISTS USER (
    ID INT AUTO_INCREMENT PRIMARY KEY,
    USERNAME VARCHAR(50) UNIQUE NOT NULL,
    FIRST_NAME VARCHAR(100),
    LAST_NAME VARCHAR(100),
    EMAIL VARCHAR(100),
    PASSWORD VARCHAR(255) NOT NULL,
    PERMISSION INT NOT NULL DEFAULT 3 COMMENT '1=Admin, 2=Moderator, 3=Normal User',
    LAST_CONNECTION_TIME DATETIME,
    STATUS VARCHAR(20) DEFAULT 'offline' COMMENT 'online, offline, away',
    BANNED BOOLEAN DEFAULT FALSE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- MESSAGE Table
-- ============================================
CREATE TABLE IF NOT EXISTS MESSAGE (
    ID INT AUTO_INCREMENT PRIMARY KEY,
    USER_ID INT NOT NULL,
    TIMESTAMP DATETIME NOT NULL,
    CONTENT TEXT NOT NULL,
    FOREIGN KEY (USER_ID) REFERENCES USER(ID) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- LOG Table
-- ============================================
CREATE TABLE IF NOT EXISTS LOG (
    ID INT AUTO_INCREMENT PRIMARY KEY,
    USER_ID INT,
    TIMESTAMP DATETIME NOT NULL,
    TYPE VARCHAR(50) NOT NULL COMMENT 'LOGIN, LOGOUT, MESSAGE_SENT, BAN, STATUS_UPDATE, PERMISSION_CHANGE',
    FOREIGN KEY (USER_ID) REFERENCES USER(ID) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Initial Users (for testing)
-- ============================================
-- Users are created using the InitDatabase.java utility
-- Run: java com.messagerie.util.InitDatabase
-- This ensures proper password hashing using SHA-256 with salt
-- 
-- Default password for all test users: "password123"
-- 
-- Test users:
-- - admin (Permission: Admin)
-- - moderator (Permission: Moderator)
-- - user1 (Permission: Normal User)
-- - user2 (Permission: Normal User)
--
-- Alternatively, you can manually insert users after generating
-- password hashes using: java com.messagerie.util.GeneratePasswordHash password123

-- Create indexes for better performance
CREATE INDEX idx_user_username ON USER(USERNAME);
CREATE INDEX idx_message_user_id ON MESSAGE(USER_ID);
CREATE INDEX idx_message_timestamp ON MESSAGE(TIMESTAMP);
CREATE INDEX idx_log_user_id ON LOG(USER_ID);
CREATE INDEX idx_log_timestamp ON LOG(TIMESTAMP);

