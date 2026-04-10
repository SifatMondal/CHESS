package PlayerStats;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.io.Serializable;
import java.util.ArrayList;

public class Player implements Serializable {
    private int rating, win, draw, loss;
    private String userName;
    private String passWord;

    private ArrayList<String> sentFriendRequests = new ArrayList<>();
    public ArrayList<String> pendingFriendRequests = new ArrayList<>();
    public ArrayList<String> friends = new ArrayList<>();

    public Player(String userName, int rating, int win, int draw, int loss) {
        this.userName = userName;
        this.rating = rating;
        this.win = win;
        this.draw = draw;
        this.loss = loss;
    }

    public Player(String userName) {
        this.userName = userName;
        rating = 1200;
        win = 0;
        draw = 0;
        loss = 0;
    }

    public void setPassWord(String passWord) {
        this.passWord = passWord;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public int friendStatus(String friend) {
        if (friend.equals(userName))
            return -2;
        if (friends.contains(friend))
            return 2;
        if (pendingFriendRequests.contains(friend))
            return 1;
        if (sentFriendRequests.contains(friend))
            return -1;
        return 0;
    }

    private void changeRating(double s, double rOpp) {
        int matchPlayed = win + loss + draw;

        int k = (matchPlayed < 30) ? 40 : ((rating < 2400) ? 20 : 10);
        double e = 1 / (1 + Math.pow(10, (rOpp - rating) / 400));

        rating += (int) Math.round(k * (s - e));

        if (rating < 1000)
            rating = 1000;
    }

    public void won(int opponentRating) {
        win++;
        changeRating(1, opponentRating);
    }

    public void lost(int opponentRating) {
        loss++;
        changeRating(0, opponentRating);
    }

    public void drawn(int opponentRating) {
        draw++;
        changeRating(0.5, opponentRating);
    }

    public String getUserName() {
        return userName;
    }

    public int getRating() {
        return rating;
    }

    public int getWin() {
        return win;
    }

    public int getDraw() {
        return draw;
    }

    public int getLoss() {
        return loss;
    }

    public boolean matchUserName(String name) {
        return this.userName.equals(name);
    }

    public boolean matchPassword(String pass) {
        return this.passWord.equals(pass);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null)
            return false;
        return this.userName.equals(((Player) obj).getUserName());
    }

    @Override
    public int hashCode() {
        return userName.hashCode(); // One line, no complexity
    }

    @Override
    public String toString() {
        return userName + "  " + rating + "  " + win + "  " + draw + "  " + loss;
    }

    public void addSentFriendRequests(String userName) {
        sentFriendRequests.add(userName);
    }

    public void removeSentFriendRequests(String userName) {
        sentFriendRequests.remove(userName);
    }

    public void addPendingFriendRequests(String userName) {
        pendingFriendRequests.add(userName);
    }

    public void removePendingFriendRequests(String userName) {
        pendingFriendRequests.remove(userName);
    }

    public void addFriends(String userName) {
        friends.add(userName);
    }

    public static void updateFile(ArrayList<Player> players) {
        try {
            PrintStream fileOut = new PrintStream(new File("src/main/playerInfo/playerData.txt"));

            for (Player player : players)
                fileOut.println(player);

            fileOut.close();

        } catch (FileNotFoundException e) {
            System.out.println("Error writing file");
        }
    }
}
