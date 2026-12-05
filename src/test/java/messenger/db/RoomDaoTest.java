package messenger.db;

import messenger.model.Room;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class RoomDaoTest {
    private Database db;
    private RoomDao roomDao;

    @BeforeEach
    void setUp() throws SQLException {
        db = new Database("jdbc:mysql://localhost:3306/messenger_test", "root", "Nikakevlo-18");
        roomDao = new RoomDao(db);

        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM messages");
            stmt.executeUpdate("DELETE FROM users");
            stmt.executeUpdate("DELETE FROM rooms WHERE name <> 'general'");
        }
    }
    @Test
    void generalExists() throws SQLException {
        Room general = roomDao.findByName("general");
        assertNotNull(general);
        assertEquals("general", general.getName());
    }
    @Test
    void findOrCreateTwiceCreatesOnlyOneRoom() throws SQLException {
        Room first = roomDao.findOrCreate("games");
        Room second = roomDao.findOrCreate("games");
        assertEquals(first.getId(), second.getId());
        assertEquals(2, roomDao.findAll().size());
    }
    @Test
    void findAllIsSortedAlphabetically() throws SQLException {
        roomDao.findOrCreate("zebra");
        roomDao.findOrCreate("alpha");

        List<Room> rooms = roomDao.findAll();
        assertEquals(3, rooms.size());
        assertEquals("alpha", rooms.get(0).getName());
        assertEquals("general", rooms.get(1).getName());
        assertEquals("zebra", rooms.get(2).getName());
    }

}
