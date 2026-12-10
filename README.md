# Messenger

a multi-client chat server built int Java 25 using TCP sockets, multithreading, MySQL, JDBC and JUnit 5. Here users can register, log in, chat in rooms, create new rooms, switch rooms, view history, see online users and send private messages.

## How to run

## 1. Set up database

1. Open MySQL workbench
2. Run sql/schema-sql to create databases and tables.
3. Make sure database url, username and password matches in ChatServer, DAO and stress tests, with your MySQL credentials.

## 2. Start the server
1. Run messenger.server.ChatServer once
2. Make sure the console prints "Server started on port 5000"

## 3. Start clients
1. In IntelliJ, open Run→Edit Configurations→ChatClient→Modify options→Allow multiple instances
2. Run messenger.client.ChatClient several times. Each tab acts as separate user.

---


## Commands
| Command | Example | When | Description |
| :--- | :--- | :--- | :--- |
| `REGISTER <username> <password>` | `REGISTER luka 1234` | Before login | Create a new account (username: 3–30 letters, digits, or `_`; password: 4+ chars). |
| `LOGIN <username> <password>` | `LOGIN luka 1234` | Before login | Log in and enter the `general` room. |
| `MSG <text>` | `MSG hey guys` | After login | Send a message (max 500 chars) to everyone in your current room. |
| `USERS` | `USERS` | After login | List all online users A→Z with their current room. |
| `HISTORY` | `HISTORY` | After login | Show the last 20 messages of your current room (oldest first). |
| `JOIN <room>` | `JOIN games` | After login | Move to another room (creates it if it doesn't exist; 2–30 lowercase letters, digits, or `-`). |
| `ROOMS` | `ROOMS` | After login | List all existing rooms A→Z. |
| `W <username> <text>` | `W nino come to games!` | After login | Send a private message to an online user in any room. |
| `QUIT` | `QUIT` | Any time | Disconnect from the server and exit the client. |


## Screenshots
### Registration, Log in and Users
![Chat session 1](docs/screenshot-1.png)
### Rooms, switching rooms, history and private messages
![Chat session 2](docs/screenshot-2.png)