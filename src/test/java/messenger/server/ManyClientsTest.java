package messenger.server;

import messenger.db.Database;
import messenger.db.MessageDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ManyClientsTest {
    private static final String testUrl="jdbc:mysql://localhost:3306/messenger_test";
    private static final String dbUser="root";
    private static final String dbPassword="Nikakevlo-18";
    private static final int port=5555;

    private Database db;
    private MessageDao messageDao;

    @BeforeEach
    void setUp() throws SQLException {
        db=new Database(testUrl,dbUser,dbPassword);
        messageDao=new MessageDao(db);

        try(Connection conn=db.getConnection(); Statement statement=conn.createStatement()){
            statement.executeUpdate("DELETE FROM messages");
            statement.executeUpdate("DELETE FROM users");
            statement.executeUpdate("DELETE FROM rooms WHERE name <> 'general'");
        }
    }
    @Test
    void tenClientsSendHundredMessagesConcurrently() throws Exception{
        Thread serverThread=new Thread(()->{
            try {
                new ChatServer(port,db).start();
            } catch (IOException ignored) {
            }
        });
        serverThread.setDaemon(true);
        serverThread.start();
        Thread.sleep(200);

        int clientCount=10;
        int messagesPerClient=100;
        int expectedTotal=clientCount*messagesPerClient;

        List<Socket> sockets=new ArrayList<>();
        List<BufferedReader> readers=new ArrayList<>();
        List<PrintWriter> writers=new ArrayList<>();

        try {
            for (int i=0;i<clientCount;i++) {
                String username="user"+i;
                Socket socket=new Socket("localhost",port);
                BufferedReader in=new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out=new PrintWriter(socket.getOutputStream(),true);

                sockets.add(socket);
                readers.add(in);
                writers.add(out);

                out.println("REGISTER "+username+" 1234");
                assertEquals("OK Registered. Please log in.",in.readLine());

                out.println("LOGIN "+username+" 1234");
                String welcome=in.readLine();
                assertTrue(welcome!=null && welcome.startsWith("OK Welcome "+username));
            }

            for (int i=0;i<clientCount;i++) {
                int expectedJoinInfos=clientCount-1-i;
                for (int j=0;j<expectedJoinInfos;j++) {
                    String info=readers.get(i).readLine();
                    assertTrue(info!=null && info.startsWith("INFO "));
                }
            }

            int[] receivedCounts=new int[clientCount];
            CountDownLatch readersDone=new CountDownLatch(clientCount);

            for (int i=0;i<clientCount;i++) {
                final int idx=i;
                BufferedReader in=readers.get(idx);
                new Thread(() -> {
                    try {
                        while (receivedCounts[idx]<expectedTotal) {
                            String line=in.readLine();
                            if (line==null) break;
                            if (line.startsWith("MSG ")) {
                                receivedCounts[idx]++;
                            }
                        }
                    } catch (IOException ignored) {
                    } finally {
                        readersDone.countDown();
                    }
                }).start();
            }

            CountDownLatch startGate=new CountDownLatch(1);
            CountDownLatch sendersDone=new CountDownLatch(clientCount);

            for (int i=0;i<clientCount;i++) {
                final int idx=i;
                PrintWriter out=writers.get(idx);
                new Thread(() -> {
                    try {
                        startGate.await();
                        for (int m=0; m<messagesPerClient;m++) {
                            out.println("MSG hello "+idx+"-"+m);
                        }
                    } catch (InterruptedException ignored) {
                    } finally {
                        sendersDone.countDown();
                    }
                }).start();
            }

            startGate.countDown();

            assertTrue(sendersDone.await(10,TimeUnit.SECONDS),"Senders did not finish in 10s");
            assertTrue(readersDone.await(10,TimeUnit.SECONDS),"Clients did not receive all 1000 messages in 10s");

            assertEquals(expectedTotal,messageDao.count());
            for (int i=0;i<clientCount;i++) {
                assertEquals(expectedTotal,receivedCounts[i],"Client user"+i+" missed messages");
            }
        } finally {
            for (Socket s : sockets) {
                try {
                    s.close();
                } catch (IOException ignored) {
                }
            }
        }
    }
}
