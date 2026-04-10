package PlayerStats;

import ChessModel.Move;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;

public class Server {
    ServerSocket serverSocket;
    private ArrayList<Player> players;
    ConcurrentHashMap<String, ServerThread> onlineUsers = new ConcurrentHashMap<>();
    ConcurrentHashMap<String, ObjectOutputStream> onlineListeners = new ConcurrentHashMap<>();
    private final String FILE_NAME = "players.dat";

    // Load & players from file
    private void load() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            players = (ArrayList<Player>) ois.readObject();
        } catch (Exception e) {
            players = new ArrayList<>(); // file not found or empty
        }
    }

    private void savePlayers() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(players);
        } catch (Exception e) {
            // to-do
        }
    }

    private void addPlayer(Player newPlayer) {
        if (players == null)
            players = new ArrayList<>();

        synchronized (players) {
            int index = 0;
            while (index < players.size() && players.get(index).getRating() > newPlayer.getRating()) {
                index++;
            }
            players.add(index, newPlayer);
        }
    }

    public Server() throws Exception {
        serverSocket = new ServerSocket(22222);
        load();

        while (true) {
            Socket socket = serverSocket.accept();
            System.out.println("Client connected...");
            new ServerThread(socket).start();

            for (Player p : players) {
                System.out.println(p.getUserName());
            }
        }

    }

    public static void main(String[] args) throws Exception {
        System.out.println("Server Started...");
        new Server();

    }

    class ServerThread extends Thread implements Serializable {
        Socket clientSocket;
        ObjectOutputStream oos;
        ObjectInputStream ois;
        Player client;

        ServerThread(Socket socket) throws Exception {
            clientSocket = socket;
            oos = new ObjectOutputStream(socket.getOutputStream());
            ois = new ObjectInputStream(socket.getInputStream());
        }

        private synchronized Player getUser(String userName, String password) throws Exception {
            synchronized (players) {
                for (Player p : players) {
                    if (p.matchUserName(userName)) {
                        if (p.matchPassword(password)) {
                            return p;
                        } else {
                            oos.writeObject("wrong password");
                            oos.flush();
                            oos.reset();
                            return null;
                        }
                    }
                }
            }

            oos.writeObject("user not found");
            oos.flush();
            oos.reset();
            return null;
        }

        private synchronized Player createAcc(String userName, String password) throws Exception {
            synchronized (players) {
                for (Player p : players) {
                    if (p.matchUserName(userName)) {
                        oos.writeObject("user already exists");
                        oos.flush();
                        oos.reset();
                        return null;
                    }
                }

                Player p = new Player(userName);
                p.setPassWord(password);
                addPlayer(p);
                savePlayers();
                return p;
            }
        }

        @Override
        public void run() {
            try {
                String t = (String) ois.readObject();

                if(t.equals("client")){
                    String[] userInfo = ((String) ois.readObject()).split(" ");
                    if (userInfo[0].equals("login")) {
                        client = getUser(userInfo[1], userInfo[2]);
                        System.out.println("Logging in...");
                    } else {
                        client = createAcc(userInfo[1], userInfo[2]);
                        System.out.println("Creating acc...");
                    }
                    if (client == null) return;
                    onlineUsers.put(client.getUserName(), this);
                    oos.writeObject("successful");
                    oos.flush();
                    oos.reset();
                }
                else if(t.startsWith("listener")){
                    onlineListeners.put(t.split(" ")[1], oos);
                }
            } catch (Exception e) {
                // To-Do
                return;
            }

            try {
                while (true) {

                    String command = (String) ois.readObject();

                    if (command.equals("exit")) {
                        onlineUsers.remove(client.getUserName());
                        clientSocket.close();
                        return;
                    } else if (command.equals("log out")) {
                        onlineUsers.remove(client.getUserName());
                        client = null; // reset current session

                        // Go back to login loop
                        while (client == null) {
                            String[] userInfo = ((String) ois.readObject()).split(" ");
                            if (userInfo[0].equals("login")) {
                                client = getUser(userInfo[1], userInfo[2]);
                            } else { // register
                                client = createAcc(userInfo[1], userInfo[2]);
                            }
                        }
                        onlineUsers.put(client.getUserName(), this);
                        oos.writeObject("successful");
                        oos.flush();
                        oos.reset();
                    } else if (command.equals("request pending friend requests")) {
                        oos.writeObject(client.pendingFriendRequests);
                        oos.flush();
                        oos.reset();
                    } else if (command.equals("request friend list")) {
                        oos.writeObject(client.friends);
                        oos.flush();
                        oos.reset();
                    }  else if (command.equals("request online player list")) {
                    // Send just the usernames
                    ArrayList<String> onlineUsernames = new ArrayList<>(onlineUsers.keySet());
                    oos.writeObject(onlineUsernames);
                        oos.flush();
                        oos.reset();

                    } else if (command.equals("request all player list")) {
                        oos.writeObject(players);
                        oos.flush();
                        oos.reset();
                    } else {
                        String[] comms = command.split(" ");
                        if (comms[0].equals("send_friend_req")) {
                            client.addSentFriendRequests(comms[1]); // userName sent
                            synchronized (players) {
                                for (Player p : players) {
                                    if (p.matchUserName(comms[1])) {
                                        p.addPendingFriendRequests(client.getUserName());
                                    }
                                }
                            }
                            savePlayers();
                        } else if (comms[0].equals("accept_friend_req")) {
                            client.removePendingFriendRequests(comms[1]);
                            client.addFriends(comms[1]);
                            synchronized (players) {
                                for (Player p : players) {
                                    if (p.matchUserName(comms[1])) {
                                        p.addFriends(client.getUserName());
                                        p.removeSentFriendRequests(client.getUserName());
                                    }
                                }
                            }
                            savePlayers();
                        } else if (comms[0].equals("cancel_friend_req")) {
                            client.removeSentFriendRequests(comms[1]);
                            synchronized (players) {
                                for (Player p : players) {
                                    if (p.matchUserName(comms[1])) {
                                        p.removePendingFriendRequests(client.getUserName());
                                    }
                                }
                            }
                            savePlayers();
                        } else if (comms[0].equals("deny_friend_req")) {
                            client.removePendingFriendRequests(comms[1]);
                            synchronized (players) {
                                for (Player p : players) {
                                    if (p.matchUserName(comms[1])) {
                                        p.removeSentFriendRequests(client.getUserName());
                                    }
                                }
                            }
                            savePlayers();
                        }

                        else if (comms[0].equals("search_user_name")) {
                            boolean notFound = true;
                            synchronized (players) {
                                for (Player p : players) {
                                    if (p.matchUserName(comms[1])) {
                                        oos.writeObject(p.getUserName());
                                        if (client.friendStatus(p.getUserName()) == -1 && !client.getUserName().equals(p.getUserName())) {
                                            oos.writeObject(p.getUserName() + "s");
                                            notFound = false;
                                        }
                                        else if (client.friendStatus(p.getUserName()) == 0 && !client.getUserName().equals(p.getUserName())) {
                                            oos.writeObject(p.getUserName() + "n");
                                            notFound = false;
                                        }
                                        oos.flush();
                                        oos.reset();
                                    }
                                }
                            }
                            if (notFound) {
                                oos.writeObject("user not found");
                                oos.flush();
                                oos.reset();
                            }
                        }
                        else if (comms[0].equals("challenge_to_game")) {
                            ServerThread opponent = onlineUsers.get(comms[1]);

                            ObjectOutputStream listeneroos = onlineListeners.get(comms[1]);
                            listeneroos.writeObject(command);
                        } else if (comms[0].equals("accepted")) {
                            System.out.println(command);
                            System.out.println(client.getUserName() +"   " + comms[1]);
                            ServerThread opponent = onlineUsers.get(comms[1]);
                            opponent.oos.writeObject("accepted");

//                            new Thread(()->{
                                if (comms[2].equals("black")) {
                                    try {
                                        conductGame(oos, ois, opponent.oos, opponent.ois);
                                    } catch (Exception e) {
                                        throw new RuntimeException(e);
                                    }
                                }
                                else {
                                    try {

                                        conductGame(opponent.oos, opponent.ois, oos, ois);
                                    } catch (Exception e) {
                                        throw new RuntimeException(e);
                                    }
                                }
//                            }).start();;

//                            }
                        }else if (comms[0].equals("rejected")) {
                            ServerThread opponent = onlineUsers.get(comms[1]);
                            opponent.oos.writeObject("rejected");
                        }
                    }
                }
            } catch (Exception e) {
                if (client != null)
                    onlineUsers.remove(client.getUserName());
            }
        }
    }


    private void conductGame(
            ObjectOutputStream whiteOut, ObjectInputStream whiteIn,
            ObjectOutputStream blackOut, ObjectInputStream blackIn
    ) {
        System.out.println("Game relay started");

        // WHITE ➜ BLACK thread
        Thread whiteToBlack = new Thread(() -> {
            try {
                while (true) {
                    Move moveFromWhite = (Move) whiteIn.readObject();

                    blackOut.writeObject(moveFromWhite);
                    blackOut.flush();
                    blackOut.reset();
                }
            } catch (Exception e) {
                System.out.println("White disconnected");
            }
        });

        // BLACK ➜ WHITE thread
        Thread blackToWhite = new Thread(() -> {
            try {
                while (true) {
                    Move moveFromBlack = (Move) blackIn.readObject();

                    whiteOut.writeObject(moveFromBlack);
                    whiteOut.flush();
                    whiteOut.reset();
                }
            } catch (Exception e) {
                System.out.println("Black disconnected");
            }
        });

        whiteToBlack.start();
        blackToWhite.start();
    }

//    private void conductGame(
//            ObjectOutputStream whiteOut, ObjectInputStream whiteIn,
//            ObjectOutputStream blackOut, ObjectInputStream blackIn
//    ) throws Exception {
//
//        System.out.println("Game started between two players");
//
//        while (true) {
//
//            // ---- WHITE TURN ----
//            Move whiteMove = (Move) whiteIn.readObject();
//            blackOut.writeObject(whiteMove);
//            blackOut.flush();
//            blackOut.reset();
//
//            // ---- BLACK TURN ----
//            Move blackMove = (Move) blackIn.readObject();
//            whiteOut.writeObject(blackMove);
//            whiteOut.flush();
//            whiteOut.reset();
//        }
//    }

//    private void conductGame(ObjectOutputStream oosWhite, ObjectInputStream oisWhite, ObjectOutputStream oosBlack,
//            ObjectInputStream oisBlack) throws Exception {
//        while (true) {
//            Object whiteMove = oisWhite.readObject();
//            if (whiteMove instanceof String) { // signal game ending
//                break;
//            }
//            oosBlack.writeObject(whiteMove);
//            System.out.println("here");
//
//            Object blackMove = oisBlack.readObject();
//            if (blackMove instanceof String) { // signal game ending
//                break;
//            }
//            oosWhite.writeObject(blackMove);
//            System.out.println("here");
//        }
    }

//}
