package messenger.db;

import messenger.model.Room;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomDao {
    private Database db;

    public RoomDao(Database db) {
        this.db = db;
    }
    public Room findByName(String name) throws SQLException{
        String sql="SELECT id,name, created_at FROM rooms WHERE name=?";
        try(Connection conn= db.getConnection();
            PreparedStatement preparedStatement=conn.prepareStatement(sql)){
            preparedStatement.setString(1,name);
            try(ResultSet rs=preparedStatement.executeQuery()){
                if(rs.next()){
                    return new Room(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getTimestamp("created_at").toLocalDateTime()
                    );
                }
            }
        }
        return null;
    }
    public Room create(String name) throws SQLException {
        String sql = "INSERT INTO rooms (name) VALUES (?)";
        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.executeUpdate();
            return findByName(name);
        }
    }
    public Room findOrCreate(String name) throws SQLException {
        Room existing = findByName(name);
        if (existing != null) {
            return existing;
        }
        return create(name);
    }
    public List<Room> findAll() throws SQLException {
        String sql = "SELECT id, name, created_at FROM rooms ORDER BY name ASC";
        List<Room> rooms = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                rooms.add(new Room(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getTimestamp("created_at").toLocalDateTime()
                ));
            }
        }
        return rooms;
    }


}
