package messenger.server;

import messenger.exception.InvalidCommandException;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class CommandParserTest {
    private final CommandParser parser = new CommandParser();

    @Test
    public void parsesZeroArgCommands() throws InvalidCommandException {
        assertEquals("HISTORY", parser.parse("HISTORY").getName());
        assertEquals(List.of(), parser.parse("HISTORY").getArgs());
        assertEquals("USERS", parser.parse("USERS").getName());
        assertEquals("QUIT", parser.parse("QUIT").getName());
        assertEquals("ROOMS", parser.parse("ROOMS").getName());
    }
    @Test
    public void parsesTwoArgCommandsAndCaseInsensitivity() throws InvalidCommandException {
        Command login = parser.parse("login luka 1234");
        assertEquals("LOGIN", login.getName());
        assertEquals(List.of("luka", "1234"), login.getArgs());
        assertEquals("luka", login.getArg(0));

        Command register = parser.parse("REGISTER nino 5678");
        assertEquals("REGISTER", register.getName());
        assertEquals(List.of("nino", "5678"), register.getArgs());
    }
    @Test
    public void parsesJoinCommand() throws InvalidCommandException {
        Command join = parser.parse("JOIN games");
        assertEquals("JOIN", join.getName());
        assertEquals(List.of("games"), join.getArgs());
    }
    @Test
    public void preservesSpacesInMsgAndWhisper() throws InvalidCommandException {
        Command msg = parser.parse("MSG hello everyone here");
        assertEquals("MSG", msg.getName());
        assertEquals(List.of("hello everyone here"), msg.getArgs());

        Command whisper = parser.parse("W nino come to games!");
        assertEquals("W", whisper.getName());
        assertEquals(List.of("nino", "come to games!"), whisper.getArgs());
    }
    @Test
    void throwsOnInvalidInputs() {
        assertThrows(InvalidCommandException.class, () -> parser.parse(""));
        assertThrows(InvalidCommandException.class, () -> parser.parse("   "));
        assertThrows(InvalidCommandException.class, () -> parser.parse("HELLO"));
        assertThrows(InvalidCommandException.class, () -> parser.parse("LOGIN luka"));
        assertThrows(InvalidCommandException.class, () -> parser.parse("LOGIN luka 1234 extra"));
        assertThrows(InvalidCommandException.class, () -> parser.parse("USERS extra"));
        assertThrows(InvalidCommandException.class, () -> parser.parse("JOIN two words"));
        assertThrows(InvalidCommandException.class, () -> parser.parse("W nino"));
        assertThrows(InvalidCommandException.class, () -> parser.parse("MSG"));
    }

}
