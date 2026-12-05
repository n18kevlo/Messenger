package messenger.db;

import messenger.model.Message;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MessageDao {
    private Database db;

    public MessageDao(Database db) {
        this.db = db;
    }
    public Message saveRoomMessage(int senderId, int roomId, String text) throws SQLException {
        String sql = "INSERT INTO messages (sender_id, room_id, text) VALUES (?, ?, ?)";
        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, senderId);
            stmt.setInt(2, roomId);
            stmt.setString(3, text);
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return findById(keys.getInt(1));
                }
            }
            throw new SQLException("Saving room message failed, no ID obtained.");
        }
    }
    public Message savePrivateMessage(int senderId, int receiverId, String text) throws SQLException {
        String sql = "INSERT INTO messages (sender_id, receiver_id, text) VALUES (?, ?, ?)";
        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, senderId);
            stmt.setInt(2, receiverId);
            stmt.setString(3, text);
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return findById(keys.getInt(1));
                }
            }
            throw new SQLException("Saving private message failed, no ID obtained.");
        }
    }
    public Message findById(int id) throws SQLException {
        String sql = """
                SELECT m.id, m.sender_id, u.username AS sender_name, m.room_id, m.receiver_id, m.text, m.sent_at
                FROM messages m
                JOIN users u ON m.sender_id = u.id
                WHERE m.id = ?
                """;
        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Message(
                            rs.getInt("id"),
                            rs.getInt("sender_id"),
                            rs.getString("sender_name"),
                            rs.getObject("room_id", Integer.class),
                            rs.getObject("receiver_id", Integer.class),
                            rs.getString("text"),
                            rs.getTimestamp("sent_at").toLocalDateTime()
                    );
                }
            }
        }
        return null;
    }
    public List<Message> findLastInRoom(int roomId, int limit) throws SQLException {
        String sql = """
                SELECT m.id, m.sender_id, u.username AS sender_name, m.room_id, m.receiver_id, m.text, m.sent_at
                FROM messages m
                JOIN users u ON m.sender_id = u.id
                WHERE m.room_id = ?
                ORDER BY m.id DESC
                LIMIT ?
                """;
        List<Message> messages = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, roomId);
            stmt.setInt(2, limit);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    messages.add(new Message(
                            rs.getInt("id"),
                            rs.getInt("sender_id"),
                            rs.getString("sender_name"),
                            rs.getObject("room_id", Integer.class),
                            rs.getObject("receiver_id", Integer.class),
                            rs.getString("text"),
                            rs.getTimestamp("sent_at").toLocalDateTime()
                    ));
                }
            }
        }
        Collections.reverse(messages);
        return messages;
    }
    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM messages";
        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }
}
