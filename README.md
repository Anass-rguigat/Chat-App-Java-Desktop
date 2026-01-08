# Instant Messaging Application

A modern, real-time instant messaging application built with Java Swing, featuring a Discord-like dark theme UI and comprehensive user management capabilities.

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Architecture](#architecture)
- [Technology Stack](#technology-stack)
- [Project Structure](#project-structure)
- [Installation](#installation)
- [Configuration](#configuration)
- [Usage](#usage)
- [User Roles and Permissions](#user-roles-and-permissions)
- [Protocol](#protocol)
- [Database Schema](#database-schema)
- [Development](#development)

## Overview

This is a client-server instant messaging application that allows users to communicate in real-time. The application features a modern, dark-themed user interface inspired by Discord, with WhatsApp/Messenger-style message bubbles. It includes comprehensive user management features for administrators and moderators.

## Features

### Core Features
- **Real-time Messaging**: Send and receive messages instantly
- **User Authentication**: Secure login system with password hashing
- **User Status**: Online/Offline status tracking
- **Modern UI**: Dark theme with professional icons and smooth animations
- **Message Bubbles**: WhatsApp/Messenger-style message display with timestamps
- **Auto-scroll**: Automatic scrolling to latest messages

### User Management
- **User Roles**: Admin, Moderator, and Normal User roles
- **Ban/Unban Users**: Moderators and Admins can ban/unban users
- **Permission Management**: Admins can change user permissions
- **User Creation**: Admins can create new user accounts
- **User List**: Admins and Moderators can view all online users

### Security
- **Password Hashing**: SHA-256 with salt for secure password storage
- **Banned User Protection**: Banned users cannot log in
- **Connection Validation**: Prevents duplicate logins
- **Input Validation**: Server-side validation for all user inputs

## Architecture

The application follows the **Model-View-Controller (MVC)** pattern:

### Client Side
- **View**: `LoginView`, `ChatView` - UI components
- **Controller**: `AuthController`, `ChatController` - Business logic
- **Model**: `UserModel`, `MessageModel` - Data models
- **Network**: `SocketClient` - Server communication

### Server Side
- **Server**: `Server` - Main server class managing connections
- **ClientHandler**: `ClientHandler` - Handles individual client connections
- **DAO Layer**: Data Access Objects for database operations
- **Models**: `User`, `Message`, `Log` - Server-side data models

### Communication
- **Protocol**: Custom text-based protocol over TCP sockets
- **Message Format**: Colon-separated or pipe-separated values
- **Real-time Updates**: Server broadcasts updates to all connected clients

## Technology Stack

- **Language**: Java 8+
- **UI Framework**: Java Swing
- **Database**: MySQL
- **Database Driver**: MySQL Connector/J 8.0.33
- **Architecture**: Client-Server with TCP Sockets
- **Design Pattern**: MVC (Model-View-Controller)

## Project Structure

```
messagerie_instantanée/
├── src/main/java/com/messagerie/
│   ├── client/
│   │   ├── controller/
│   │   │   ├── AuthController.java      # Authentication logic
│   │   │   └── ChatController.java      # Chat functionality
│   │   ├── model/
│   │   │   ├── MessageModel.java        # Message data model
│   │   │   └── UserModel.java          # User data model
│   │   ├── network/
│   │   │   └── SocketClient.java        # Network communication
│   │   └── view/
│   │       ├── ChatView.java            # Main chat interface
│   │       ├── LoginView.java           # Login interface
│   │       ├── IconManager.java         # Icon rendering
│   │       └── ModernUI.java           # UI styling utilities
│   ├── server/
│   │   ├── Server.java                  # Main server class
│   │   └── ClientHandler.java           # Client connection handler
│   ├── dao/
│   │   ├── UserDAO.java                 # User data access interface
│   │   ├── MessageDAO.java              # Message data access interface
│   │   ├── LogDAO.java                  # Log data access interface
│   │   └── impl/
│   │       ├── UserDAOImpl.java         # User DAO implementation
│   │       ├── MessageDAOImpl.java      # Message DAO implementation
│   │       └── LogDAOImpl.java          # Log DAO implementation
│   ├── model/
│   │   ├── User.java                    # Server-side user model
│   │   ├── Message.java                 # Server-side message model
│   │   └── Log.java                     # Log model
│   └── util/
│       ├── DatabaseConnection.java      # Database connection manager
│       └── PasswordUtil.java            # Password hashing utilities
├── database/
│   ├── schema.sql                       # Database schema
│   └── init_users.sql                  # Initial user data
└── README.md                            # This file
```

## Installation

### Prerequisites
- Java JDK 8 or higher
- MySQL Server 5.7 or higher
- MySQL Connector/J 8.0.33 (included in project)

### Database Setup

1. Create a MySQL database:
```sql
CREATE DATABASE messagerie_db;
```

2. Run the schema script:
```sql
SOURCE database/schema.sql;
```

3. (Optional) Initialize test users:
```sql
SOURCE database/init_users.sql;
```

### Configuration

Edit `src/main/resources/database.properties`:
```properties
db.url=jdbc:mysql://localhost:3306/messagerie_db
db.username=your_username
db.password=your_password
```

### Compilation

Use the provided batch file:
```bash
compile.bat
```

Or compile manually:
```bash
javac -cp "src/main/webapp/WEB-INF/lib/mysql-connector-j-8.0.33.jar" -d build/classes src/main/java/com/messagerie/**/*.java
```

## Usage

### Starting the Server

```bash
run_server.bat
```

Or manually:
```bash
java -cp "build/classes;src/main/webapp/WEB-INF/lib/mysql-connector-j-8.0.33.jar" com.messagerie.server.Server
```

The server will start on port 12345 by default.

### Starting the Client

```bash
run_client.bat
```

Or manually:
```bash
java -cp "build/classes;src/main/webapp/WEB-INF/lib/mysql-connector-j-8.0.33.jar" com.messagerie.client.controller.AuthController
```

### Login

1. Enter your username and password
2. Click "Login" or press Enter
3. Upon successful login, the chat interface will open

### Sending Messages

1. Type your message in the input field at the bottom
2. Click "Send" or press Enter
3. Messages appear in WhatsApp/Messenger-style bubbles

### Admin/Moderator Features

- **View User List**: Online members are displayed in the sidebar (Admin/Moderator only)
- **Ban User**: Select a user and click "Ban"
- **Unban User**: Select a banned user and click "Unban"
- **Change Permission**: Select a user and click "Change Permission" (Admin only)
- **Create User**: Click "Create User" to add a new user (Admin only)

## User Roles and Permissions

### Admin (Permission Level 1)
- Full access to all features
- Can change user permissions
- Can create new users
- Can ban/unban users
- Can view user list

### Moderator (Permission Level 2)
- Can ban/unban users
- Can view user list
- Cannot change permissions
- Cannot create users

### Normal User (Permission Level 3)
- Can send and receive messages
- Cannot access admin features
- Cannot view user list

## Protocol

### Client to Server Messages

#### Login
```
LOGIN:username:password
```

#### Send Message
```
SEND_MESSAGE:content
```

#### Logout
```
LOGOUT
```

#### Request User List
```
REFRESH_USER_LIST
```

#### Ban User (Admin/Moderator)
```
BAN_USER:username
```

#### Unban User (Admin/Moderator)
```
UNBAN_USER:username
```

#### Change Permission (Admin)
```
CHANGE_PERMISSION:username:permission_level
```

#### Create User (Admin)
```
CREATE_USER:username:password:firstName:lastName:permission:email
```

### Server to Client Messages

#### Login Success
```
LOGIN_SUCCESS:username:permission_level
```

#### Login Failed
```
LOGIN_FAILED:error_message
```

#### Message Received
```
MESSAGE|username|timestamp|content
```
or (legacy format):
```
MESSAGE:username:timestamp:content
```

#### User List
```
USER_LIST:username1,status1,permission1,banned1;username2,status2,permission2,banned2;...
```

#### Status Update
```
STATUS_UPDATE:username:status
```

#### Success Messages
```
BAN_SUCCESS:message
UNBAN_SUCCESS:message
PERMISSION_CHANGE_SUCCESS:message
CREATE_USER_SUCCESS:message
```

#### Error Messages
```
ERROR:error_message
BANNED:reason
```

## Database Schema

### USER Table
```sql
CREATE TABLE USER (
    ID INT PRIMARY KEY AUTO_INCREMENT,
    USERNAME VARCHAR(50) UNIQUE NOT NULL,
    FIRST_NAME VARCHAR(100),
    LAST_NAME VARCHAR(100),
    EMAIL VARCHAR(100),
    PASSWORD VARCHAR(255) NOT NULL,
    PERMISSION INT NOT NULL,
    STATUS VARCHAR(20) DEFAULT 'offline',
    BANNED BOOLEAN DEFAULT FALSE
);
```

### MESSAGE Table
```sql
CREATE TABLE MESSAGE (
    ID INT PRIMARY KEY AUTO_INCREMENT,
    USER_ID INT NOT NULL,
    CONTENT TEXT NOT NULL,
    TIMESTAMP DATETIME NOT NULL,
    FOREIGN KEY (USER_ID) REFERENCES USER(ID)
);
```

### LOG Table
```sql
CREATE TABLE LOG (
    ID INT PRIMARY KEY AUTO_INCREMENT,
    USER_ID INT NOT NULL,
    LOG_TYPE VARCHAR(20) NOT NULL,
    TIMESTAMP DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (USER_ID) REFERENCES USER(ID)
);
```

## Development

### Code Style
- Clean, professional code without comments
- Self-documenting variable and method names
- MVC pattern for separation of concerns
- Consistent naming conventions

### Key Classes

#### Client Side
- **AuthController**: Handles user authentication
- **ChatController**: Manages chat functionality and server communication
- **ChatView**: Main chat interface with message bubbles
- **LoginView**: Login interface
- **SocketClient**: TCP socket client for server communication
- **ModernUI**: UI styling utilities with Discord-inspired theme
- **IconManager**: Professional vector icon rendering

#### Server Side
- **Server**: Main server managing client connections
- **ClientHandler**: Handles individual client sessions
- **UserDAOImpl**: User data access operations
- **MessageDAOImpl**: Message data access operations
- **PasswordUtil**: Password hashing and verification

### Adding New Features

1. **Client Side**: Add UI components in `ChatView` or `LoginView`
2. **Controller**: Add business logic in `ChatController` or `AuthController`
3. **Server Side**: Add command handling in `ClientHandler`
4. **Database**: Update schema and DAO implementations if needed
5. **Protocol**: Define message format and update both client and server

### Testing

1. Start the server
2. Launch multiple client instances
3. Test login with different user roles
4. Test messaging between users
5. Test admin/moderator features
6. Test ban/unban functionality
7. Test permission changes

## License

This project is for educational purposes.

## Author

Developed as a school exercise project.
