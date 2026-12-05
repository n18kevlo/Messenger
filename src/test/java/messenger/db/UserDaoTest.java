package messenger.db;

import messenger.exception.UsernameTakenException;
import messenger.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

public class UserDaoTest {
    private Database db;
    private UserDao userDao;

    @BeforeEach
    void setUp() throws SQLException {
        db = new Database("jdbc:mysql://localhost:3306/messenger_test", "root", "Nikakevlo-18");
        userDao = new UserDao(db);

        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM messages");
            stmt.executeUpdate("DELETE FROM users");
            stmt.executeUpdate("DELETE FROM rooms WHERE name <> 'general'");
        }
    }
    @Test
    void registerReturnsUserWithId() throws SQLException, UsernameTakenException {
        User user = userDao.register("luka", "1234");
        assertTrue(user.getId() > 0);
        assertEquals("luka", user.getUsername());
        assertNotNull(user.getCreatedAt());
    }
    @Test
    void registerDuplicateThrowsException() throws SQLException, UsernameTakenException {
        userDao.register("luka", "1234");
        assertThrows(UsernameTakenException.class, () -> userDao.register("luka", "5678"));
    }
    @Test
    void findByUsernameReturnsNullIfNotFound() throws SQLException {
        assertNull(userDao.findByUsername("unknown"));
    }
    @Test
    void checkLoginWorksWithRightAndWrongPassword() throws SQLException, UsernameTakenException {
        userDao.register("luka", "1234");

        assertNotNull(userDao.checkLogin("luka", "1234"));
        assertNull(userDao.checkLogin("luka", "wrong"));
        assertNull(userDao.checkLogin("nobody", "1234"));
    }
}
