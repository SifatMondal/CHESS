package ControlFlow;

import EngineClient.StockfishClient;
import PlayerStats.Player;
import javafx.scene.image.Image;
import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Objects;
import java.util.Scanner;

public class PreLoad {
    public static Media introMedia;

    public static StockfishClient stockfishClient;

    public static ArrayList<Player> players;

    public static AudioClip buttonClickSound;
    public static AudioClip buttonHoverSound;
    public static AudioClip pageTurnSound;

    public static Image GAME_CONTROL_BG_IMG;
    public static Image GAME_BOARD_BG_IMG;
    public static Image MENU_BG_IMG;
    public static Image MEMBER_1;
    public static Image MEMBER_2;
    public static Image MEMBER_3;
    public static Image[] botImages;


    public static void preLoadAll() {
        loadIntroMedia();
        loadMenubgImg();
        loadPlayerlist();
        loadBotSectionImg();
        loadAboutUsImg();
        loadSound();

        new Thread(() -> {

            loadGameImg();
            loadStockfish();
//            loadLeaderboardImg();

        }).start();

    }

    public static void loadIntroMedia(){
        try {
            String videoPath = PreLoad.class.getResource("/videos/Intro.mp4").toExternalForm();
            introMedia = new Media(videoPath);
        } catch (Exception e) {
            System.out.println("Intro video not found: " + e.getMessage());
        }
    }

    public static void loadMenubgImg() {
        MENU_BG_IMG = new Image(
                Objects.requireNonNull(MultiplayerGame.class.getResource("/images/bgImage.png")).toExternalForm()
        );

    }

    public static void loadSound() {
        try {
            URL clickUrl = PreLoad.class.getResource("/sounds/click.wav");
            URL hoverUrl = PreLoad.class.getResource("/sounds/hover.wav");
            URL pageUrl = PreLoad.class.getResource("/sounds/page.mp3");
            buttonClickSound = new AudioClip(clickUrl.toExternalForm());
//            if (hoverUrl != null) buttonHoverSound = new AudioClip(hoverUrl.toExternalForm());
            pageTurnSound = new AudioClip(pageUrl.toExternalForm());

        } catch (Exception e) {
            System.out.println("Could not load sound files");
        }

    }

    public static void loadPlayerlist() {
        try {
            loadPlayerData();
        } catch (FileNotFoundException e) {
            System.out.println("File not found: " + e.getMessage());
        }
    }

    public static void loadBotSectionImg() {
        botImages = new Image[10];

        for(int i = 0; i< 10; i++){
            botImages[i] = new Image(
                    Objects.requireNonNull(MultiplayerGame.class.getResource("/images/bot" + (i+1) + ".jpg")).toExternalForm()
            );
        }

    }

    public static void loadGameImg() {
        GAME_CONTROL_BG_IMG = new Image(
                Objects.requireNonNull(MultiplayerGame.class.getResource("/images/gameBG1.jpg")).toExternalForm()
        );
        GAME_BOARD_BG_IMG = new Image(
                Objects.requireNonNull(MultiplayerGame.class.getResource("/images/demo.jpg")).toExternalForm()
        );

    }

    public static void loadAboutUsImg(){
        MEMBER_1 = new Image(
                Objects.requireNonNull(MultiplayerGame.class.getResource("/images/member1.jpg")).toExternalForm()
        );
        MEMBER_2 = new Image(
                Objects.requireNonNull(MultiplayerGame.class.getResource("/images/member2.jpg")).toExternalForm()
        );
        MEMBER_3 = new Image(
                Objects.requireNonNull(MultiplayerGame.class.getResource("/images/member3.jpg")).toExternalForm()
        );
    }


    public static void loadStockfish() {
        // Initialize Stockfish client
        stockfishClient = new StockfishClient();
        try {
            // Determine the path based on your OS
            String enginePath;
            String os = System.getProperty("os.name").toLowerCase();
            if (os.contains("win")) {
                enginePath = "src/engine/stockfish.exe";  // Windows
            } else {
                enginePath = "src/engine/stockfish";      // Mac/Linux
            }

            stockfishClient.startEngine(enginePath);

        } catch (IOException e) {
            System.err.println("Failed to start Stockfish: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // HELPERS

    private static void loadPlayerData() throws FileNotFoundException {
        players = new ArrayList<>();

        FileInputStream inputStream = new FileInputStream(
                new File("src/main/playerInfo/playerData.txt"));
        Scanner scanner = new Scanner(inputStream);
        scanner.useDelimiter("\\s{2,}");
        while (scanner.hasNext()) {
            String name = scanner.next();
            int rating = scanner.nextInt();
            int win = scanner.nextInt();
            int draw = scanner.nextInt();
            int loss = scanner.nextInt();
            players.add(new Player(name, rating, win, draw, loss));
        }
        scanner.close();
    }
}
