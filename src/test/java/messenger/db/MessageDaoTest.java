package messenger.db;

import messenger.exception.UsernameTakenException;
import messenger.model.Message;
import messenger.model.Room;
import messenger.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MessageDaoTest {
    private Database db;
    private UserDao userDao;
    private RoomDao roomDao;
    private MessageDao messageDao;

    @BeforeEach
    void setUp() throws SQLException {
        db = new Database("jdbc:mysql://localhost:3306/messenger_test", "root", "Nikakevlo-18");
        userDao = new UserDao(db);
        roomDao = new RoomDao(db);
        messageDao = new MessageDao(db);

        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM messages");
            stmt.executeUpdate("DELETE FROM users");
            stmt.executeUpdate("DELETE FROM rooms WHERE name <> 'general'");
        }
    }
    @Test
    void saveRoomAndPrivateMessagesReturnCompleteData() throws SQLException, UsernameTakenException {
        User luka = userDao.register("luka", "1234");
        User nino = userDao.register("nino", "5678");
        Room general = roomDao.findByName("general");

        Message roomMsg = messageDao.saveRoomMessage(luka.getId(), general.getId(), "hello room");
        assertTrue(roomMsg.getId() > 0);
        assertEquals("luka", roomMsg.getSenderName());
        assertEquals("hello room", roomMsg.getText());
        assertFalse(roomMsg.isPrivate());
        assertNotNull(roomMsg.getSentAt());

        Message privMsg = messageDao.savePrivateMessage(luka.getId(), nino.getId(), "secret");
        assertTrue(privMsg.getId() > 0);
        assertEquals("luka", privMsg.getSenderName());
        assertEquals(nino.getId(), privMsg.getReceiverId());
        assertTrue(privMsg.isPrivate());
        assertNotNull(privMsg.getSentAt());
    }
    @Test
    void findLastInRoomReturnsNewest20OldestFirstAndExcludesOtherRooms() throws SQLException, UsernameTakenException {
        User luka = userDao.register("luka", "1234");
        Room general = roomDao.findByName("general");
        Room games = roomDao.findOrCreate("games");

        for (int i = 1; i <= 25; i++) {
            messageDao.saveRoomMessage(luka.getId(), general.getId(), "msg " + i);
        }
        messageDao.saveRoomMessage(luka.getId(), games.getId(), "other room msg");

        List<Message> last20 = messageDao.findLastInRoom(general.getId(), 20);
        assertEquals(20, last20.size());
        assertEquals("msg 6", last20.get(0).getText());
        assertEquals("msg 25", last20.get(19).getText());
    }
}

