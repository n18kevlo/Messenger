package messenger.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class ChatClient {
    static void main(String[] args) {
        try (Socket socket=new Socket("localhost",5000);
             BufferedReader in=new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out=new PrintWriter(socket.getOutputStream(),true);
             Scanner scanner=new Scanner(System.in)){

            System.out.println("Connected to localhost:5000");

            Thread listenerThread=new Thread(new ServerListener(in));
            listenerThread.start();

            while (scanner.hasNextLine()) {
                String input=scanner.nextLine();
                out.println(input);
                if (input.trim().toUpperCase().equals("QUIT")){
                    break;
                }
            }
        }catch(IOException e){
            System.out.println("Cannot connect to localhost:5000. Is the server running?");
        }
    }
}
