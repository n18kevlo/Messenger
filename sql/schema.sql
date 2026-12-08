DROP DATABASE IF EXISTS messenger;
DROP DATABASE IF EXISTS messenger_test;

CREATE DATABASE messenger;
CREATE DATABASE messenger_test;

USE messenger;

CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(30) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_username CHECK (CHAR_LENGTH(username) >= 3)     -- this constraint ensures that username is minimum 3 characters long
);

CREATE TABLE rooms (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(30) NOT NULL UNIQUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_name CHECK (CHAR_LENGTH(name) >= 2)      -- this constraint ensures that room name is minimum 2 characters long
);

CREATE TABLE messages (
    id INT PRIMARY KEY AUTO_INCREMENT,
    sender_id INT NOT NULL,
    room_id INT NULL,
    receiver_id INT NULL,
    text VARCHAR(500) NOT NULL,
    sent_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE,    --if a user account is deleted, remove all messages sent by that user
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE,      --if a room is deleted, remove all messages belonging to that room
    FOREIGN KEY (receiver_id) REFERENCES users(id) ON DELETE CASCADE,  --if a recipient user is deleted, remove private messages addressed to them
    CONSTRAINT chk_ids CHECK ((room_id IS NULL) <> (receiver_id IS NULL)), --ensures every message is either a room message or a private message
    CONSTRAINT chk_text CHECK (CHAR_LENGTH(text) >= 1)  --prevents empty messages from being stored in the database
);

INSERT INTO rooms (name) VALUES ('general');

USE messenger_test;

CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(30) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_username CHECK (CHAR_LENGTH(username) >= 3) --ensures that room usernames meet the minimum required length of 3 characters
);

CREATE TABLE rooms (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(30) NOT NULL UNIQUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_name CHECK (CHAR_LENGTH(name) >= 2) --ensures that room names meet the minimum required length of 2 characters
);

CREATE TABLE messages (
    id INT PRIMARY KEY AUTO_INCREMENT,
    sender_id INT NOT NULL,
    room_id INT NULL,
    receiver_id INT NULL,
    text VARCHAR(500) NOT NULL,
    sent_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE, --if a user account is deleted, remove all messages sent by that user
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE,  --if a room is deleted, remove all messages belonging to that room
    FOREIGN KEY (receiver_id) REFERENCES users(id) ON DELETE CASCADE, --if a recipient user is deleted, remove private messages addressed to them
    CONSTRAINT chk_ids CHECK ((room_id IS NULL) <> (receiver_id IS NULL)), --ensures every message is either a room message or a private message
    CONSTRAINT chk_text CHECK (CHAR_LENGTH(text) >= 1) --prevents empty messages from being stored in the database
);

INSERT INTO rooms (name) VALUES ('general');