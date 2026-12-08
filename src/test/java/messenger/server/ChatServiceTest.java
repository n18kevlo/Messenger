package messenger.server;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ChatServiceTest {
    private ChatService service;

    @BeforeEach
    void setUp() {
        service=new ChatService();
    }
    private Recipient createRecipient(String username, String room, List<String> inbox) {
        return new Recipient() {
            @Override
            public String getUsername() {
                return username;
            }

            @Override
            public String getCurrentRoom() {
                return room;
            }

            @Override
            public void send(String line) {
                inbox.add(line);
            }
        };
    }
    @Test
    void addOnline_duplicateUsernameReturnsFalse() {
        Recipient luka1=createRecipient("luka", "general", new ArrayList<>());
        Recipient luka2=createRecipient("luka", "games", new ArrayList<>());

        assertTrue(service.addOnline(luka1));
        assertFalse(service.addOnline(luka2));
        assertTrue(service.isOnline("luka"));
    }
    @Test
    void removeOnline_removesUser() {
        Recipient luka=createRecipient("luka", "general", new ArrayList<>());
        service.addOnline(luka);

        service.removeOnline("luka");
        assertFalse(service.isOnline("luka"));
    }
    @Test
    void broadcastToRoom_reachesOnlySameRoomAndSkipsExceptUsername() {
        List<String> lukaInbox=new ArrayList<>();
        List<String> ninoInbox=new ArrayList<>();
        List<String> gioInbox=new ArrayList<>();

        service.addOnline(createRecipient("luka", "general", lukaInbox));
        service.addOnline(createRecipient("nino", "general", ninoInbox));
        service.addOnline(createRecipient("gio", "games", gioInbox));

        service.broadcastToRoom("general", "INFO luka joined general", "luka");

        assertTrue(lukaInbox.isEmpty());
        assertEquals(List.of("INFO luka joined general"), ninoInbox);
        assertTrue(gioInbox.isEmpty());

        service.broadcastToRoom("general", "MSG [14:05] luka: hi", null);

        assertEquals(List.of("MSG [14:05] luka: hi"), lukaInbox);
        assertEquals(List.of("INFO luka joined general", "MSG [14:05] luka: hi"), ninoInbox);
        assertTrue(gioInbox.isEmpty());
    }
    @Test
    void sendPrivate_deliversToOnlineAndReturnsFalseWhenOffline() {
        List<String> ninoInbox=new ArrayList<>();
        service.addOnline(createRecipient("nino", "games", ninoInbox));

        assertTrue(service.sendPrivate("nino", "PRIVATE [14:07] luka: hey"));
        assertEquals(List.of("PRIVATE [14:07] luka: hey"), ninoInbox);

        assertFalse(service.sendPrivate("gio", "PRIVATE [14:08] luka: you there?"));
    }
    @Test
    void countInRoom_countsOnlyUsersInGivenRoom() {
        service.addOnline(createRecipient("luka", "general", new ArrayList<>()));
        service.addOnline(createRecipient("nino", "general", new ArrayList<>()));
        service.addOnline(createRecipient("gio", "games", new ArrayList<>()));

        assertEquals(2, service.countInRoom("general"));
        assertEquals(1, service.countInRoom("games"));
        assertEquals(0, service.countInRoom("homework"));
    }
    @Test
    void onlineUsers_returnsSortedDefensiveCopy() {
        service.addOnline(createRecipient("nino", "games", new ArrayList<>()));
        service.addOnline(createRecipient("gio", "general", new ArrayList<>()));
        service.addOnline(createRecipient("luka", "general", new ArrayList<>()));

        List<String> users = service.onlineUsers();
        assertEquals(List.of("gio (general)", "luka (general)", "nino (games)"), users);

        users.clear();
        assertEquals(3, service.onlineUsers().size());
    }



}
