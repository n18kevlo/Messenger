package messenger.server;

import java.util.*;

public class ChatService {
    private Map<String,Recipient> online=new HashMap<>();

    public synchronized boolean addOnline(Recipient r){
        if(online.containsKey(r.getUsername())){
            return false;
        }
        online.put(r.getUsername(),r);
        return true;
    }
    public synchronized void removeOnline(String username){
        online.remove(username);
    }
    public synchronized boolean isOnline(String username){
        return online.containsKey(username);
    }
    public synchronized void broadcastToRoom(String room, String line, String exceptUsername) {
        List<Recipient> recipients = new ArrayList<>(online.values());
        for (int i = 0; i < recipients.size(); i++) {
            Recipient r=recipients.get(i);
            if (room.equals(r.getCurrentRoom()) && !r.getUsername().equals(exceptUsername)) {
                r.send(line);
            }
        }
    }
    public synchronized boolean sendPrivate(String toUsername,String line){
        Recipient r=online.get(toUsername);
        if(r==null){
            return false;
        }
        r.send(line);
        return true;
    }
    public synchronized int countInRoom(String room){
        int count=0;
        List<Recipient> recipients=new ArrayList<>(online.values());
        for(int i=0;i<online.size();i++){
            Recipient r=recipients.get(i);
            if(r.getCurrentRoom().equals(room)){
                count++;
            }
    }
        return count;
}
    public synchronized List<String> onlineUsers(){
        List<String> list=new ArrayList<>();
        List<Recipient> recipients=new ArrayList<>(online.values());
        for(int i=0;i<recipients.size();i++){
            Recipient r=recipients.get(i);
            list.add(r.getUsername()+" ("+r.getCurrentRoom()+")");
        }
        Collections.sort(list);
        return list;
    }


}
