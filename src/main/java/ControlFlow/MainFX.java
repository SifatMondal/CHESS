package ControlFlow;

import Design.MenuUtils;
import Design.MenuUtils.PlayerSectionResult;
import PlayerStats.Player;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.media.AudioClip;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Popup;
import javafx.stage.Stage;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.layout.StackPane;
import javafx.scene.control.Label;
import javafx.animation.FadeTransition;
import javafx.stage.Window;
import javafx.util.Duration;


public class MainFX extends Application implements GameControlListener {

    // ------------------------------------------------------------------
    // State
    // ------------------------------------------------------------------
    public String currentUserName;

    public static Socket socket;
    public static ObjectOutputStream oos;
    public static ObjectInputStream ois;

    /** Null when no user is logged in (guest or not yet authenticated). */
    public static String currentUsername = null;

    /** Background thread that listens for server-pushed events (e.g. incoming challenges). */
    private Thread serverListenerThread;
    private volatile boolean serverListenerRunning = false;

    ArrayList<Player> players;

    private Stage primaryStage;
    private BorderPane rootLayout;
    private Scene mainScene;

    // Settings option
    public static boolean isBoardFlip = true; // change later to saved even after exit
    public static boolean soundEnabled = true; // change later to saved even after exit
    public static boolean highlightLastMove = true;

    // Game-setup fields — populated when the new-game screen is shown
    private Popup errorPopup;
    private TextField whitePlayerNameField;
    private TextField blackPlayerNameField;
    private ToggleGroup whitePlayerTypeGroup;
    private ToggleGroup blackPlayerTypeGroup;
    private Button selectedTimeButton;
    private Button selectedBotButton;  // stores the selected bot option button (null if none)
    private String selectedGameMode = "multiplayer";
    Button selectedSideWhiteBtn;
    Button selectedSideBlackBtn;
    private int compSelectedSide = 0;

    // Sound
    private AudioClip buttonClickSound;
    //    private AudioClip buttonHoverSound;
    private AudioClip pageTurnSound;

    private Image MENU_BG_IMG;
    private Image[] botImages;


    // Singleton — so other classes (Leaderboard, etc.) can call back
    private static MainFX instance;

    public static MainFX getInstance() {
        return instance;
    }

    // ------------------------------------------------------------------
    // Application entry point
    // ------------------------------------------------------------------

    private StackPane rootStack;

    @Override
    public void start(Stage stage) {

        PreLoad.preLoadAll();

        players          = PreLoad.players;
        buttonClickSound = PreLoad.buttonClickSound;
//        buttonHoverSound = PreLoad.buttonHoverSound;
        pageTurnSound    = PreLoad.pageTurnSound;
        MENU_BG_IMG      = PreLoad.MENU_BG_IMG;
        botImages        = PreLoad.botImages;

        instance          = this;
        this.primaryStage = stage;

        rootLayout = new BorderPane();
        rootStack  = new StackPane(rootLayout);
        mainScene  = new Scene(rootStack, 710, 800);

        // Set window icon
        primaryStage.getIcons().add(
                new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/icon.png")))
        );

        primaryStage.setScene(mainScene);
        primaryStage.setTitle("ChessiFy");
        primaryStage.show();
        showIntro();

        errorPopup = MenuUtils.createErrorPopup(rootLayout.getScene().getWindow());


    }

    private void showIntro() {
        try {
            // Load the static image
            Image introImage = new Image(Objects.requireNonNull(
                    getClass().getResourceAsStream("/images/icon.png")
            ));

            ImageView imageView = new ImageView(introImage);
            imageView.setPreserveRatio(true);
//            imageView.setFitWidth(710);  // Set to your window width
//            imageView.setFitHeight(800); // Set to your window height
            imageView.fitWidthProperty().bind(mainScene.widthProperty());
            imageView.fitHeightProperty().bind(mainScene.heightProperty());

            Label hint = new Label("Click Anywhere to Continue");
            hint.setStyle(
                    "-fx-font-size: 16px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-font-family: 'Times New Roman';" +
                            "-fx-text-fill: white;" +
                            "-fx-effect: dropshadow(gaussian, black, 6, 0, 0, 2);"
            );

            StackPane introPane = new StackPane();
            introPane.setStyle("-fx-background-color: black;");
            introPane.getChildren().addAll(imageView, hint);
            StackPane.setAlignment(hint, Pos.BOTTOM_CENTER);
            StackPane.setMargin(hint, new Insets(0, 0, 48, 0));

            // build login/signup page behind intro first, then overlay intro on top
            showLoginSignup();
            rootStack.getChildren().add(introPane);

            Runnable transitionToMenu = () -> {
                FadeTransition fade = new FadeTransition(Duration.millis(400), introPane);
                fade.setFromValue(1.0);
                fade.setToValue(0.0);
                fade.setOnFinished(e -> {
                    rootStack.getChildren().remove(introPane);
                });
                fade.play();
            };

            introPane.setOnMouseClicked(e -> {
                introPane.setOnMouseClicked(null);
                transitionToMenu.run();
            });

            // Auto-transition after a few seconds (optional)
            Timeline autoTransition = new Timeline(
                    new KeyFrame(Duration.seconds(15), e -> {
                        introPane.setOnMouseClicked(null);
                        transitionToMenu.run();
                    })
            );
            autoTransition.play();

        } catch (Exception e) {
            System.out.println("Intro image not found, skipping: " + e.getMessage());
            showLoginSignup();
        }
    }
    /**
     * Starts a daemon thread that reads server-pushed messages while the user
     * is on any menu screen. When a challenge arrives the thread shows a
     * JavaFX popup; if accepted it launches an OnlineGame.
     */
    ObjectOutputStream listeneroos;
    ObjectInputStream listenerois;
    private void startServerListener() {
        if (serverListenerRunning) return; // already running
        serverListenerRunning = true;

        serverListenerThread = new Thread(() -> {
            try {
//                while (serverListenerRunning && ois != null) {
//                    Object raw = ois.readObject();
//                    if (!(raw instanceof String)) continue;
//                    String msg = (String) raw;

                    // The server sends "challenge_to_game <challenger> <side>"
                    // where <side> is the side the CHALLENGER chose (white/black),
                    // so WE play the opposite.

                Socket listenerSocket = new Socket("127.0.0.1", 22222);
                listeneroos =  new ObjectOutputStream(listenerSocket.getOutputStream());
                listenerois = new ObjectInputStream(listenerSocket.getInputStream());

                System.out.println(currentUsername);
                listeneroos.writeObject("listener " + currentUsername);

                String msg  = (String) listenerois.readObject();
                    if (msg.startsWith("challenge_to_game")) {
                        String[] parts = msg.split(" ");
                        String challenger = parts[parts.length - 1];
                        String challengerSide = parts[2]; // "white" or "black"
                        boolean iAmWhiteIncoming = challengerSide.equals("black");

                        // Ask the server for the time string — we get it from the popup
                        // The server protocol sends the time as part of the challenge.
                        // For simplicity we embed it: "challenge_to_game opp white 5+3"
                        String timeStr = (parts.length >= 4) ? parts[3] : "5+0";

                        javafx.application.Platform.runLater(() ->
                                showIncomingChallengePopup(challenger, timeStr, iAmWhiteIncoming)
                        );
                    }
//                }
            } catch (Exception e) {
                // Socket closed or error — stop listening
                serverListenerRunning = false;
            }
        });
        serverListenerThread.setDaemon(true);
        serverListenerThread.start();
    }

    /** Stops the background server listener (called before handing the socket to OnlineGame). */
    private void stopServerListener() {
        serverListenerRunning = false;
        if (serverListenerThread != null) serverListenerThread.interrupt();
    }

    /**
     * Shows a popup asking the user to accept or decline an incoming challenge.
     * Runs on the JavaFX thread.
     */
    private void showIncomingChallengePopup(String challenger, String timeStr, boolean iAmWhite) {
        String sideStr  = iAmWhite ? "White ♔" : "Black ♚";
        String details  = "From: " + challenger + "\nTime: " + timeStr + "\nYou play: " + sideStr;

        // Build a themed card popup
        String cardStyle =
                "-fx-background-color: linear-gradient(to bottom, #0a2a4a 0%, #1a5a8a 50%, #0a2a4a 100%);" +
                        "-fx-background-radius: 15; -fx-border-color: #FFD700; -fx-border-width: 2;" +
                        "-fx-border-radius: 15; -fx-padding: 24 32 24 32;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 15, 0, 0, 5);";

        Label titleLbl = new Label("\u2694 Game Challenge!");
        titleLbl.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-font-family: 'Times New Roman';" +
                "-fx-text-fill: #FFD700; -fx-effect: dropshadow(gaussian, #8B0000, 5, 0, 0, 2);");

        Label detailLbl = new Label(details);
        detailLbl.setStyle("-fx-font-size: 14px; -fx-font-family: 'Times New Roman'; -fx-text-fill: white;" +
                "-fx-line-spacing: 4;");
        detailLbl.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        Button acceptBtn = MenuUtils.createMenuButton("Accept \u2714", 140, 40);
        Button declineBtn = MenuUtils.createMenuButton("Decline \u2716", 140, 40);

        HBox btnRow = new HBox(20, acceptBtn, declineBtn);
        btnRow.setAlignment(Pos.CENTER);

        VBox card = new VBox(16, titleLbl, detailLbl, btnRow);
        card.setAlignment(Pos.CENTER);
        card.setStyle(cardStyle);
        card.setMaxWidth(360);

        Popup popup = new Popup();
        popup.setAutoHide(false);
        popup.setHideOnEscape(false);
        popup.getContent().add(card);

        Window window = rootLayout.getScene().getWindow();

        popup.setOnShown(ev -> {
            popup.setX(window.getX() + (window.getWidth()  - popup.getWidth())  / 2);
            popup.setY(window.getY() + (window.getHeight() - popup.getHeight()) / 2);
        });



        // Inside showIncomingChallengePopup (The Acceptor side)
        acceptBtn.setOnAction(ev -> {
            playClickSound();
            popup.hide();
            new Thread(() -> {
                try {
                    // Send exactly what the server expects to see
                    oos.writeObject("accepted " + challenger + " " + (iAmWhite? "black" : "white"));
                    oos.flush();

                    stopServerListener();
                    Platform.runLater(() -> {
//                        OnlineGame game = new OnlineGame(
//                                timeStr, currentUsername, challenger,
//                                iAmWhite, socket, oos, ois
//                        );
                        OnlineGame game = new OnlineGame(iAmWhite, oos, ois);
                        game.setGameControlListener(this);
                        rootLayout.setCenter(game.getMainLayout());
                    });
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }).start();
        });
//        acceptBtn.setOnAction(ev -> {
//            playClickSound();
//            popup.hide();
//            new Thread(() -> {
//                try {
//                    oos.writeObject("accepted " + challenger);
//                    // Stop menu listener — OnlineGame takes over the socket
//                    stopServerListener();
//                    javafx.application.Platform.runLater(() -> {
//                        OnlineGame game = new OnlineGame(
//                                timeStr, currentUsername, challenger,
//                                iAmWhite, socket, oos, ois
//                        );
//                        game.setGameControlListener(this);
//                        rootLayout.setCenter(game.getMainLayout());
//                    });
//                } catch (Exception ex) {
//                    javafx.application.Platform.runLater(() ->
//                            MenuUtils.showErrorPopup(errorPopup, "Server error", window)
//                    );
//                }
//            }).start();
//        });

        declineBtn.setOnAction(ev -> {
            playClickSound();
            popup.hide();
            new Thread(() -> {
                try { oos.writeObject("rejected " + challenger); }
                catch (Exception ignored) {}
            }).start();
        });

        popup.show(window);
    }

    // ------------------------------------------------------------------
    // Sound
    // ------------------------------------------------------------------

    public void playClickSound() {
        if (soundEnabled && buttonClickSound != null) buttonClickSound.play();
    }

//    public void playHoverSound() {
//        if (soundEnabled && buttonHoverSound != null) buttonHoverSound.play();
//    }

    private void playPageSound() {
        if (soundEnabled && pageTurnSound != null) pageTurnSound.play();
    }

    // ------------------------------------------------------------------
    // Login / Sign-Up Page
    // ------------------------------------------------------------------

    private void showLoginSignup() {
        MenuUtils.applyBackgroundStyle(rootLayout);

        // ── Shared field styles (matching the game's theme) ───────────────
        String fieldStyle =
                "-fx-background-color: rgba(10,42,74,0.85);" +
                        "-fx-border-color: linear-gradient(to bottom, #181717 0%, #b3b0b0 50%, #181717 100%);" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-family: 'Times New Roman';" +
                        "-fx-prompt-text-fill: #aaaaaa;" +
                        "-fx-padding: 8 12 8 12;";

        String labelStyle =
                "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-family: 'Times New Roman';" +
                        "-fx-text-fill: #FFD700;";

        String cardStyle =
                "-fx-background-color: linear-gradient(to bottom, #0a2a4a 0%, #1a5a8a 50%, #0a2a4a 100%);" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: linear-gradient(to bottom, #181717 0%, #b3b0b0 50%, #181717 100%);" +
                        "-fx-border-width: 3;" +
                        "-fx-border-radius: 15;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 15, 0, 0, 5);" +
                        "-fx-padding: 30 40 30 40;";

        String tabActiveStyle =
                "-fx-background-color: linear-gradient(to bottom, #1a5a8a, #0a2a4a);" +
                        "-fx-text-fill: #FFD700;" +
                        "-fx-font-size: 15px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-family: 'Times New Roman';" +
                        "-fx-border-color: #FFD700;" +
                        "-fx-border-width: 0 0 2 0;" +
                        "-fx-cursor: hand;" +
                        "-fx-background-radius: 8 8 0 0;" +
                        "-fx-padding: 10 30 10 30;";

        String tabInactiveStyle =
                "-fx-background-color: rgba(10,42,74,0.4);" +
                        "-fx-text-fill: #aaaaaa;" +
                        "-fx-font-size: 15px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-family: 'Times New Roman';" +
                        "-fx-border-color: transparent;" +
                        "-fx-border-width: 0 0 2 0;" +
                        "-fx-cursor: hand;" +
                        "-fx-background-radius: 8 8 0 0;" +
                        "-fx-padding: 10 30 10 30;";

        // ── Tab buttons ───────────────────────────────────────────────────
        Button loginTab  = new Button("Login");
        Button signupTab = new Button("Sign Up");
        loginTab.setStyle(tabActiveStyle);
        signupTab.setStyle(tabInactiveStyle);

        // ── LOGIN FORM ────────────────────────────────────────────────────
        Label loginUsernameLabel = new Label("Username");
        loginUsernameLabel.setStyle(labelStyle);
        TextField loginUsernameField = new TextField();
        loginUsernameField.setPromptText("Enter your username");
        loginUsernameField.setStyle(fieldStyle);
        loginUsernameField.setMaxWidth(300);

        Label loginPasswordLabel = new Label("Password");
        loginPasswordLabel.setStyle(labelStyle);
        PasswordField loginPasswordField = new PasswordField();
        loginPasswordField.setPromptText("Enter your password");
        loginPasswordField.setStyle(fieldStyle);
        loginPasswordField.setMaxWidth(300);

        Button loginBtn = MenuUtils.createMenuButton("Login", 220, 45);
        loginBtn.setOnAction(e -> {
            playClickSound();
            // TODO: implement login logic
            String userName = loginUsernameField.getText().toLowerCase();
            String password = loginPasswordField.getText();
            try{
                socket = new Socket("127.0.0.1", 22222);
                oos = new ObjectOutputStream(socket.getOutputStream());
                ois = new ObjectInputStream(socket.getInputStream());
                oos.writeObject("client");
                String msg = "login " + userName + " " + password;
                oos.writeObject(msg);
                String resp = (String) ois.readObject();
                if (resp.equals("successful")) {
                    currentUsername = userName;
                    startServerListener();
                    showMainMenu();
                } else if (resp.equals("user not found")){
                    MenuUtils.showErrorPopup(errorPopup, "Username not found", rootLayout.getScene().getWindow());
                    socket.close();
                }
                else if(resp.equals("wrong password")){
                    MenuUtils.showErrorPopup(errorPopup, "Wrong Password", rootLayout.getScene().getWindow());
                    socket.close();
                }
            } catch (Exception sE){
                MenuUtils.showErrorPopup(errorPopup, "Error connecting Server", rootLayout.getScene().getWindow());
            }
        });

        Button loginGuestBtn = new Button("Continue as Guest");
        loginGuestBtn.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #aaaaaa;" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-family: 'Times New Roman';" +
                        "-fx-cursor: hand;" +
                        "-fx-underline: true;"
        );
        loginGuestBtn.setOnMouseEntered(e -> loginGuestBtn.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #FFD700;" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-family: 'Times New Roman';" +
                        "-fx-cursor: hand;" +
                        "-fx-underline: true;"
        ));
        loginGuestBtn.setOnMouseExited(e -> loginGuestBtn.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #aaaaaa;" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-family: 'Times New Roman';" +
                        "-fx-cursor: hand;" +
                        "-fx-underline: true;"
        ));
        loginGuestBtn.setOnAction(e -> {
            playClickSound();
            showMainMenu(); // Guest skips straight to main menu
        });

        VBox loginForm = new VBox(14);
        loginForm.setAlignment(Pos.CENTER);
        loginForm.getChildren().addAll(
                loginUsernameLabel, loginUsernameField,
                loginPasswordLabel, loginPasswordField,
                loginBtn,
                loginGuestBtn
        );

        // ── SIGN-UP FORM ──────────────────────────────────────────────────
        Label signupUsernameLabel = new Label("Username");
        signupUsernameLabel.setStyle(labelStyle);
        TextField signupUsernameField = new TextField();
        signupUsernameField.setPromptText("Choose a username");
        signupUsernameField.setStyle(fieldStyle);
        signupUsernameField.setMaxWidth(300);

//        Label signupEmailLabel = new Label("Email");
//        signupEmailLabel.setStyle(labelStyle);
//        TextField signupEmailField = new TextField();
//        signupEmailField.setPromptText("Enter your email");
//        signupEmailField.setStyle(fieldStyle);
//        signupEmailField.setMaxWidth(300);

        Label signupPasswordLabel = new Label("Password");
        signupPasswordLabel.setStyle(labelStyle);
        PasswordField signupPasswordField = new PasswordField();
        signupPasswordField.setPromptText("Create a password");
        signupPasswordField.setStyle(fieldStyle);
        signupPasswordField.setMaxWidth(300);

//        Label signupConfirmLabel = new Label("Confirm Password");
//        signupConfirmLabel.setStyle(labelStyle);
//        PasswordField signupConfirmField = new PasswordField();
//        signupConfirmField.setPromptText("Re-enter your password");
//        signupConfirmField.setStyle(fieldStyle);
//        signupConfirmField.setMaxWidth(300);

        Button signupBtn = MenuUtils.createMenuButton("Create Account", 220, 45);
        signupBtn.setOnAction(e -> {
            playClickSound();
            // TODO: implement sign-up logic
            String userName = signupUsernameField.getText().toLowerCase();
            String password = signupPasswordField.getText();

            if(userName.contains(" ")) {
                MenuUtils.showErrorPopup(errorPopup, "Space Not Allowed", rootLayout.getScene().getWindow());
            }
            else if(userName.length() < 6) {
                MenuUtils.showErrorPopup(errorPopup, "Username too short", rootLayout.getScene().getWindow());
            }
            else if(password.length() < 5) {
                MenuUtils.showErrorPopup(errorPopup, "Password too short", rootLayout.getScene().getWindow());
            } else {
                try {
                    socket = new Socket("127.0.0.1", 22222);
                    oos = new ObjectOutputStream(socket.getOutputStream());
                    ois = new ObjectInputStream(socket.getInputStream());
                    oos.writeObject("client");
                    String msg = "signup " + userName + " " + password;
                    oos.writeObject(msg);
                    String resp = (String) ois.readObject();
                    if (resp.equals("successful")) {
                        currentUsername = userName;
                        startServerListener();
                        showMainMenu();
                    } else if (resp.equals("user already exists")) {
                        socket.close();
                        MenuUtils.showErrorPopup(errorPopup, "Username already taken", rootLayout.getScene().getWindow());
                    }
                } catch (Exception sE) {
                    MenuUtils.showErrorPopup(errorPopup, "Error connecting Server", rootLayout.getScene().getWindow());
                }
            }
        });

        Button signGuestBtn = new Button("Continue as Guest");
        signGuestBtn.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #aaaaaa;" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-family: 'Times New Roman';" +
                        "-fx-cursor: hand;" +
                        "-fx-underline: true;"
        );
        signGuestBtn.setOnMouseEntered(e -> signGuestBtn.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #FFD700;" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-family: 'Times New Roman';" +
                        "-fx-cursor: hand;" +
                        "-fx-underline: true;"
        ));
        signGuestBtn.setOnMouseExited(e -> signGuestBtn.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #aaaaaa;" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-family: 'Times New Roman';" +
                        "-fx-cursor: hand;" +
                        "-fx-underline: true;"
        ));
        signGuestBtn.setOnAction(e -> {
            playClickSound();
            showMainMenu(); // Guest skips straight to main menu
        });
        VBox signupForm = new VBox(14);
        signupForm.setAlignment(Pos.CENTER);
//        signupForm.getChildren().addAll(
//                signupUsernameLabel, signupUsernameField,
//                signupEmailLabel, signupEmailField,
//                signupPasswordLabel, signupPasswordField,
//                signupConfirmLabel, signupConfirmField,
//                signupBtn, signGuestBtn
//        );
        signupForm.getChildren().addAll(
                signupUsernameLabel, signupUsernameField,
                signupPasswordLabel, signupPasswordField,
                signupBtn, signGuestBtn
        );

        // ── Card body — swaps between login/signup forms ──────────────────
        VBox cardBody = new VBox(20);
        cardBody.setAlignment(Pos.CENTER);
        cardBody.setStyle(cardStyle);
        cardBody.setMaxWidth(420);
        cardBody.getChildren().add(loginForm); // start on login

        // ── Tab switching ─────────────────────────────────────────────────
        loginTab.setOnAction(e -> {
            playClickSound();
            loginTab.setStyle(tabActiveStyle);
            signupTab.setStyle(tabInactiveStyle);
            cardBody.getChildren().setAll(loginForm);
        });
        signupTab.setOnAction(e -> {
            playClickSound();
            signupTab.setStyle(tabActiveStyle);
            loginTab.setStyle(tabInactiveStyle);
            cardBody.getChildren().setAll(signupForm);
        });

        // ── Tab row ───────────────────────────────────────────────────────
        HBox tabRow = new HBox(0, loginTab, signupTab);
        tabRow.setAlignment(Pos.CENTER);

        // ── Title / logo label ────────────────────────────────────────────
        Label titleLabel = new Label("♟  ChessiFy");
        titleLabel.setStyle(
                "-fx-font-size: 36px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-family: 'Times New Roman';" +
                        "-fx-text-fill: linear-gradient(to bottom, #FFD700, #B8860B);" +
                        "-fx-effect: dropshadow(gaussian, #8B0000, 8, 0, 0, 3);"
        );

        // ── Outer wrapper ─────────────────────────────────────────────────
        VBox centerWrapper = new VBox(18);
        centerWrapper.setAlignment(Pos.CENTER);
        centerWrapper.getChildren().addAll(titleLabel, tabRow, cardBody);

        BorderPane content = new BorderPane();
        content.setCenter(centerWrapper);

        rootLayout.setCenter(content);
        rootLayout.setTop(null);
        rootLayout.setBottom(null);
    }

    // ------------------------------------------------------------------
    // Main Menu
    // ------------------------------------------------------------------

    private void showMainMenu() {
        MenuUtils.applyBackgroundStyle(rootLayout);

        // MenuUtils creates styled buttons — MainFX wires the actions
        Button playBtn        = MenuUtils.createMenuButton("Play Game",   250, 50);
        Button friendsBtn     = MenuUtils.createMenuButton("Friends \uD83D\uDC65",  250, 50);
        Button leaderboardBtn = MenuUtils.createMenuButton("Leaderboard", 250, 50);
        Button settingsBtn    = MenuUtils.createMenuButton("Settings",    250, 50);
        Button rulebookBtn    = MenuUtils.createMenuButton("Rulebook",    250, 50);
        Button aboutBtn       = MenuUtils.createMenuButton("About Us",    250, 50);
        Button exitBtn        = MenuUtils.createMenuButton("Exit",        100, 35);

        playBtn.setOnAction(e -> {
            playClickSound();
            showGameSelectionMenu();
        });
        friendsBtn.setOnAction(e -> {
            playClickSound();
            showFriendsPage();
        });
        leaderboardBtn.setOnAction(e -> {
            playClickSound();
            showLeaderboard();
        });
        settingsBtn.setOnAction(e -> {
            playClickSound();
            showSettings();
        });
        rulebookBtn.setOnAction(e -> {
            playClickSound();
            showRulebook();
        });
        aboutBtn.setOnAction(e -> {
            playClickSound();
            showAboutUs();
        });
        exitBtn.setOnAction(e -> {
            playClickSound();
            primaryStage.close();
        });


        Button authBtn;
        if (currentUsername == null) {
            authBtn = MenuUtils.createMenuButton("Sign In", 100, 35);
            authBtn.setOnAction(e -> {
                playClickSound();
                showLoginSignup();
            });
        } else {
            authBtn = MenuUtils.createMenuButton("Log Out", 100, 35);
            authBtn.setOnAction(e -> {
                playClickSound();
                stopServerListener();
                currentUsername = null;
                try {
                    if (oos != null) oos.writeObject("log out");
                } catch (Exception ignored) {}
                showLoginSignup();
            });
        }

        VBox menu = new VBox(40);
        menu.setAlignment(Pos.CENTER);
        menu.setPadding(new Insets(50, 0, 20, 0));
        menu.getChildren().addAll(playBtn, friendsBtn, leaderboardBtn, settingsBtn, rulebookBtn, aboutBtn);


        Region bottomSpacer = new Region();
        HBox.setHgrow(bottomSpacer, Priority.ALWAYS);
        HBox bottomBar = new HBox();
        bottomBar.setAlignment(Pos.BOTTOM_CENTER);
        bottomBar.setPadding(new Insets(20, 50, 50, 50));
        bottomBar.getChildren().addAll(authBtn, bottomSpacer, exitBtn);

        BorderPane mainContent = new BorderPane();
        mainContent.setCenter(menu);
        mainContent.setBottom(bottomBar);

        rootLayout.setCenter(mainContent);
        rootLayout.setTop(null);
        rootLayout.setBottom(null);
    }


    private ArrayList<String> currentFriendsList;
    private ArrayList<String> friendRequestsList;

    /** Shared card style — identical to the bot-selection / login cards */
    private String friendCardStyle() {
        return "-fx-background-color: linear-gradient(to bottom, #0a2a4a 0%, #1a5a8a 50%, #0a2a4a 100%);" +
                "-fx-background-radius: 15;" +
                "-fx-border-color: linear-gradient(to bottom, #181717 0%, #b3b0b0 50%, #181717 100%);" +
                "-fx-border-width: 3;" +
                "-fx-border-radius: 15;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 15, 0, 0, 5);" +
                "-fx-padding: 25 35 25 35;";
    }

    /** Gold section-title style */
    private String friendTitleStyle() {
        return "-fx-font-size: 20px;" +
                "-fx-font-weight: bold;" +
                "-fx-font-family: 'Times New Roman';" +
                "-fx-text-fill: linear-gradient(to bottom, #FFD700, #B8860B);" +
                "-fx-effect: dropshadow(gaussian, #8B0000, 5, 0, 0, 2);";
    }

    /** Thin gold fading divider (reused from bot section style) */
    private Region friendDivider() {
        Region line = new Region();
        line.setPrefHeight(1);
        line.setMaxHeight(1);
        line.setMaxWidth(460);
        line.setStyle(
                "-fx-background-color: linear-gradient(" +
                        "to right, transparent 0%, #FFD700 20%, #FFD700 80%, transparent 100%);" +
                        "-fx-opacity: 0.4;"
        );
        return line;
    }


    private void showFriendsPage() {
        MenuUtils.applyBackgroundStyle(rootLayout);

        // ── Top bar ───────────────────────────────────────────────────────
        Button backBtn     = MenuUtils.createBackButton();
        Button mainMenuBtn = MenuUtils.createMainMenuButton();
        backBtn.setOnAction(e -> { playClickSound(); showMainMenu(); });
        mainMenuBtn.setOnAction(e -> { playClickSound(); showMainMenu(); });
        HBox topBar = MenuUtils.createTopBar(backBtn, mainMenuBtn);

        // ── Page title ────────────────────────────────────────────────────
        Label pageTitle = new Label("Friends \uD83D\uDC65");
        pageTitle.setStyle(friendTitleStyle() + "-fx-font-size: 28px;");

        // ── Two hub buttons ───────────────────────────────────────────────
        Button currentFriendsBtn = MenuUtils.createMenuButton("Current Friends", 260, 55);
        Button newFriendsBtn     = MenuUtils.createMenuButton("New Friends",      260, 55);

        currentFriendsBtn.setOnAction(e -> { playClickSound(); showCurrentFriends(); });
        newFriendsBtn.setOnAction(e -> { playClickSound(); showNewFriends(); });

        VBox hubBox = new VBox(30);
        hubBox.setAlignment(Pos.CENTER);
        hubBox.setStyle(friendCardStyle());
        hubBox.setMaxWidth(380);
        hubBox.getChildren().addAll(pageTitle, friendDivider(), currentFriendsBtn, newFriendsBtn);

        VBox centerWrapper = new VBox(hubBox);
        centerWrapper.setAlignment(Pos.CENTER);

        BorderPane content = new BorderPane();
        content.setTop(topBar);
        content.setCenter(centerWrapper);

        rootLayout.setCenter(content);
        rootLayout.setTop(null);
        rootLayout.setBottom(null);
    }

    private void showCurrentFriends() {
        MenuUtils.applyBackgroundStyle(rootLayout);


        Button backBtn     = MenuUtils.createBackButton();
        Button mainMenuBtn = MenuUtils.createMainMenuButton();
        backBtn.setOnAction(e -> { playClickSound(); showFriendsPage(); });
        mainMenuBtn.setOnAction(e -> { playClickSound(); showMainMenu(); });
        HBox topBar = MenuUtils.createTopBar(backBtn, mainMenuBtn);


        Label title = new Label("Current Friends");
        title.setStyle(friendTitleStyle());


        VBox friendRows = new VBox(12);
        friendRows.setAlignment(Pos.TOP_CENTER);

        try {
            oos.writeObject("request friend list");
            currentFriendsList = (ArrayList<String>) ois.readObject();
        } catch (Exception sE){
            MenuUtils.showErrorPopup(errorPopup, "Server disconnected", rootLayout.getScene().getWindow());
        }

        if (currentFriendsList.isEmpty()) {
            Label emptyLabel = new Label("No friends yet — go make some! \uD83D\uDE04");
            emptyLabel.setStyle(
                    "-fx-font-size: 14px;" +
                            "-fx-font-family: 'Times New Roman';" +
                            "-fx-text-fill: #aaaaaa;" +
                            "-fx-font-style: italic;"
            );
            friendRows.getChildren().add(emptyLabel);
        } else {
            for (String username : currentFriendsList) {
                // Username label
                Label nameLabel = new Label("\u265F  " + username);
                nameLabel.setStyle(
                        "-fx-font-size: 15px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-font-family: 'Times New Roman';" +
                                "-fx-text-fill: white;"
                );
                nameLabel.setMinWidth(200);

                HBox row = new HBox(20);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setStyle(
                        "-fx-background-color: rgba(255,255,255,0.05);" +
                                "-fx-background-radius: 8;" +
                                "-fx-border-color: rgba(255,215,0,0.2);" +
                                "-fx-border-radius: 8;" +
                                "-fx-border-width: 1;" +
                                "-fx-padding: 10 15 10 15;"
                );
                row.getChildren().add(nameLabel);
                friendRows.getChildren().add(row);
            }
        }

        ScrollPane scrollPane = new ScrollPane(friendRows);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle(
                "-fx-background: transparent;" +
                        "-fx-background-color: transparent;" +
                        "-fx-border-color: transparent;"
        );
        scrollPane.setPrefHeight(350);

        VBox card = new VBox(16);
        card.setAlignment(Pos.TOP_CENTER);
        card.setStyle(friendCardStyle());
        card.setMaxWidth(480);
        card.getChildren().addAll(title, friendDivider(), scrollPane);

        VBox centerWrapper = new VBox(card);
        centerWrapper.setAlignment(Pos.CENTER);
        centerWrapper.setPadding(new Insets(20, 0, 20, 0));

        BorderPane content = new BorderPane();
        content.setTop(topBar);
        content.setCenter(centerWrapper);

        rootLayout.setCenter(content);
        rootLayout.setTop(null);
        rootLayout.setBottom(null);
    }


    private void showNewFriends() {
        MenuUtils.applyBackgroundStyle(rootLayout);

        Button backBtn     = MenuUtils.createBackButton();
        Button mainMenuBtn = MenuUtils.createMainMenuButton();
        backBtn.setOnAction(e -> { playClickSound(); showFriendsPage(); });
        mainMenuBtn.setOnAction(e -> { playClickSound(); showMainMenu(); });
        HBox topBar = MenuUtils.createTopBar(backBtn, mainMenuBtn);

        String fieldStyle =
                "-fx-background-color: rgba(10,42,74,0.85);" +
                        "-fx-border-color: linear-gradient(to bottom, #181717 0%, #b3b0b0 50%, #181717 100%);" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-family: 'Times New Roman';" +
                        "-fx-prompt-text-fill: #aaaaaa;" +
                        "-fx-padding: 8 12 8 12;";

        String subTitleStyle =
                "-fx-font-size: 17px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-family: 'Times New Roman';" +
                        "-fx-text-fill: #FFD700;";


        Label addFriendTitle = new Label("\uD83D\uDD0D  Add Friend");
        addFriendTitle.setStyle(subTitleStyle);

        TextField searchField = new TextField();
        searchField.setPromptText("Search username...");
        searchField.setStyle(fieldStyle);
        searchField.setMaxWidth(280);

        Button searchBtn = MenuUtils.createMenuButton("Search", 110, 36);

        HBox searchRow = new HBox(10, searchField, searchBtn);
        searchRow.setAlignment(Pos.CENTER);

        HBox searchResultRow = new HBox(14);
        searchResultRow.setAlignment(Pos.CENTER);
        searchResultRow.setVisible(false);

        Label resultNameLabel = new Label();
        resultNameLabel.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-family: 'Times New Roman';" +
                        "-fx-text-fill: white;"
        );
        resultNameLabel.setMinWidth(160);


        Button addFriendBtn = new Button("\u2795 Add");
        addFriendBtn.setStyle(
                "-fx-background-color: rgba(46,125,50,0.8);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-family: 'Times New Roman';" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: #4caf50;" +
                        "-fx-border-radius: 8;" +
                        "-fx-border-width: 1;" +
                        "-fx-cursor: hand;" +
                        "-fx-padding: 6 14 6 14;"
        );

        Button cancelRequestBtn = new Button("\u23F3 Cancel Request");   // ⏳ Cancel Request
        cancelRequestBtn.setStyle(
                "-fx-background-color: rgba(125,46,46,0.8);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-family: 'Times New Roman';" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: #e57373;" +
                        "-fx-border-radius: 8;" +
                        "-fx-border-width: 1;" +
                        "-fx-cursor: hand;" +
                        "-fx-padding: 6 14 6 14;"
        );

        addFriendBtn.setOnAction(e -> {
            playClickSound();
            try {
                String targetUser = resultNameLabel.getText().split(" {2}")[1];
                oos.writeObject("send_friend_req " + targetUser);

                String resp = (String) ois.readObject();
                if(resp.equals("user not found")){
                    MenuUtils.showErrorPopup(errorPopup, "User unavailable", rootLayout.getScene().getWindow());
                }

                searchResultRow.getChildren().setAll(resultNameLabel, cancelRequestBtn);
                searchResultRow.setVisible(true);

            } catch( Exception sE){
                System.out.println(sE.getMessage());
                MenuUtils.showErrorPopup(errorPopup, "Server disconnected", rootLayout.getScene().getWindow());
            }
        });


        cancelRequestBtn.setOnAction(e -> {
            playClickSound();
            try {
                String targetUser = resultNameLabel.getText().split(" {2}")[1];
                oos.writeObject("cancel_friend_req " + targetUser);
//                    searchResultRow.getChildren().setAll(resultNameLabel, addFriendBtn);
                    searchResultRow.getChildren().setAll();

            } catch(Exception sE){
                System.out.println(sE);
                MenuUtils.showErrorPopup(errorPopup, "Server disconnected", rootLayout.getScene().getWindow());
            }
        });

        // Initially show addFriendBtn; your server logic swaps it for cancelRequestBtn
        searchResultRow.getChildren().addAll(resultNameLabel, addFriendBtn);

        searchBtn.setOnAction(e -> {
            playClickSound();
            try {
                String targetUser = searchField.getText();
                oos.writeObject("search_user_name " + targetUser);
                System.out.println(targetUser);
                String resp = (String) ois.readObject();
                System.out.println(resp);

                if (resp.equals("user not found")) {
                    MenuUtils.showErrorPopup(errorPopup, "No player found", rootLayout.getScene().getWindow());
                } else {
                    resultNameLabel.setText("\u265F  " + targetUser);
                    if(resp.charAt(resp.length() - 1) == 's')
                        searchResultRow.getChildren().setAll(resultNameLabel, cancelRequestBtn);
                    else
                        searchResultRow.getChildren().setAll(resultNameLabel, addFriendBtn);
                    searchResultRow.setVisible(true);
                }
            } catch( Exception sE){
                System.out.println(sE.getMessage());
                MenuUtils.showErrorPopup(errorPopup, "Server disconnected", rootLayout.getScene().getWindow());
            }
        });

        VBox addFriendSection = new VBox(12, addFriendTitle, searchRow, searchResultRow);
        addFriendSection.setAlignment(Pos.CENTER);

        // ════════════════════════════════════════════════════════════════
        // SECTION 2 — Friend Requests
        // ════════════════════════════════════════════════════════════════
        Label requestsTitle = new Label("\uD83D\uDCEC  Friend Requests");
        requestsTitle.setStyle(subTitleStyle);

        VBox requestRows = new VBox(10);
        requestRows.setAlignment(Pos.TOP_CENTER);

        try {
            oos.writeObject("request pending friend requests");
            friendRequestsList = (ArrayList<String>) ois.readObject();
        } catch (Exception sE){
            System.out.println(sE.getMessage());
            MenuUtils.showErrorPopup(errorPopup, "Server disconnected", rootLayout.getScene().getWindow());
        }

        if (friendRequestsList.isEmpty()) {
            Label emptyLabel = new Label("No pending requests");
            emptyLabel.setStyle(
                    "-fx-font-size: 13px;" +
                            "-fx-font-family: 'Times New Roman';" +
                            "-fx-text-fill: #aaaaaa;" +
                            "-fx-font-style: italic;"
            );
            requestRows.getChildren().add(emptyLabel);
        } else {
            for (String requester : friendRequestsList) {
                Label reqName = new Label("\u265F  " + requester);
                reqName.setStyle(
                        "-fx-font-size: 14px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-font-family: 'Times New Roman';" +
                                "-fx-text-fill: white;"
                );
                reqName.setMinWidth(160);

                Button acceptBtn = new Button("\u2714 Accept");   // ✔ Accept
                acceptBtn.setStyle(
                        "-fx-background-color: rgba(46,125,50,0.8);" +
                                "-fx-text-fill: white;" +
                                "-fx-font-size: 13px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-font-family: 'Times New Roman';" +
                                "-fx-background-radius: 8;" +
                                "-fx-border-color: #4caf50;" +
                                "-fx-border-radius: 8;" +
                                "-fx-border-width: 1;" +
                                "-fx-cursor: hand;" +
                                "-fx-padding: 5 12 5 12;"
                );
                acceptBtn.setOnAction(e -> {
                    playClickSound();
                    try {
                        oos.writeObject("accept_friend_req " + requester);

                        friendRequestsList.remove(requester);
                        showNewFriends(); //update the UI

                    } catch( Exception sE){
                        System.out.println(sE);
                        MenuUtils.showErrorPopup(errorPopup, "Server disconnected", rootLayout.getScene().getWindow());
                    }
                });

                Button denyBtn = new Button("\u2716 Deny");   // ✖ Deny
                denyBtn.setStyle(
                        "-fx-background-color: rgba(125,46,46,0.8);" +
                                "-fx-text-fill: white;" +
                                "-fx-font-size: 13px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-font-family: 'Times New Roman';" +
                                "-fx-background-radius: 8;" +
                                "-fx-border-color: #e57373;" +
                                "-fx-border-radius: 8;" +
                                "-fx-border-width: 1;" +
                                "-fx-cursor: hand;" +
                                "-fx-padding: 5 12 5 12;"
                );
                denyBtn.setOnAction(e -> {
                    playClickSound();
                    try {
                        oos.writeObject("deny_friend_req " + requester);

                        // Remove the request from UI list
                        friendRequestsList.remove(requester);
                        showNewFriends(); // update the UI

                    } catch(Exception sE){
                        System.out.println(sE.getMessage());
                        MenuUtils.showErrorPopup(errorPopup, "Server disconnected", rootLayout.getScene().getWindow());
                    }
                });

                HBox row = new HBox(16, reqName, acceptBtn, denyBtn);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setStyle(
                        "-fx-background-color: rgba(255,255,255,0.05);" +
                                "-fx-background-radius: 8;" +
                                "-fx-border-color: rgba(255,215,0,0.2);" +
                                "-fx-border-radius: 8;" +
                                "-fx-border-width: 1;" +
                                "-fx-padding: 8 14 8 14;"
                );
                requestRows.getChildren().add(row);
            }
        }

        ScrollPane requestsScroll = new ScrollPane(requestRows);
        requestsScroll.setFitToWidth(true);
        requestsScroll.setStyle(
                "-fx-background: transparent;" +
                        "-fx-background-color: transparent;" +
                        "-fx-border-color: transparent;"
        );
        requestsScroll.setPrefHeight(200);

        VBox requestsSection = new VBox(12, requestsTitle, requestsScroll);
        requestsSection.setAlignment(Pos.TOP_CENTER);

        // ── Assemble full card ────────────────────────────────────────────
        VBox card = new VBox(20);
        card.setAlignment(Pos.TOP_CENTER);
        card.setStyle(friendCardStyle());
        card.setMaxWidth(500);
        card.getChildren().addAll(
                addFriendSection,
                friendDivider(),
                requestsSection
        );

        ScrollPane outerScroll = new ScrollPane(card);
        outerScroll.setFitToWidth(true);
        outerScroll.setStyle(
                "-fx-background: transparent;" +
                        "-fx-background-color: transparent;" +
                        "-fx-border-color: transparent;"
        );

        VBox centerWrapper = new VBox(outerScroll);
        centerWrapper.setAlignment(Pos.CENTER);
        centerWrapper.setPadding(new Insets(20, 60, 20, 60));

        BorderPane content = new BorderPane();
        content.setTop(topBar);
        content.setCenter(centerWrapper);

        rootLayout.setCenter(content);
        rootLayout.setTop(null);
        rootLayout.setBottom(null);
    }


    private void showLeaderboard() {
        Leaderboard.getInstance().show(
                rootLayout, players,
                this::showMainMenu,
                this::showMainMenu
        );
    }

    private void showGameSelectionMenu() {
        MenuUtils.applyBackgroundStyle(rootLayout);

        Button backBtn = MenuUtils.createBackButton();
        Button mainMenuBtn = MenuUtils.createMainMenuButton();
        backBtn.setOnAction(e -> {
            playClickSound();
            showMainMenu();
        });
        mainMenuBtn.setOnAction(e -> {
            playClickSound();
            showMainMenu();
        });
        HBox topBar = MenuUtils.createTopBar(backBtn, mainMenuBtn);

        Button offlineGameBtn = MenuUtils.createMenuButton("Offline", 250, 50);
        Button onlineGameBtn = MenuUtils.createMenuButton("Online", 250, 50);
        offlineGameBtn.setOnAction(e -> {
            playClickSound();
            showOfflineGameSelectionMenu();
        });
        onlineGameBtn.setOnAction(e -> {
            playClickSound();
            if (currentUsername == null) {
                MenuUtils.showErrorPopup(errorPopup, "Login or SignUp", rootLayout.getScene().getWindow());
            } else {
                showOnlineGameSelectionMenu();
            }
        });

        VBox centerContent = new VBox(30);
        centerContent.setAlignment(Pos.CENTER);
        centerContent.setPadding(new Insets(0, 0, 100, 0));
        centerContent.getChildren().addAll(offlineGameBtn, onlineGameBtn);

        BorderPane content = new BorderPane();
        content.setTop(topBar);
        content.setCenter(centerContent);
        rootLayout.setCenter(content);
    }


    // online side choice: 1 = white, 2 = black, 0 = not chosen
    private int onlineSelectedSide = 0;
    private Button onlineSideWhiteBtn;
    private Button onlineSideBlackBtn;
    private Button onlineSelectedTimeButton;

    private void showOnlineGameSelectionMenu() {
        MenuUtils.applyBackgroundStyle(rootLayout);

        Button backBtn     = MenuUtils.createBackButton();
        Button mainMenuBtn = MenuUtils.createMainMenuButton();
        backBtn.setOnAction(e -> { playClickSound(); showGameSelectionMenu(); });
        mainMenuBtn.setOnAction(e -> { playClickSound(); showMainMenu(); });
        HBox topBar = MenuUtils.createTopBar(backBtn, mainMenuBtn);

        // ── Reset selections ──────────────────────────────────────────────
        onlineSelectedSide = 0;
        onlineSelectedTimeButton = null;

        // ── Side selector (same style as bot section) ─────────────────────
        String sideActiveStyle = "-fx-background-color: rgba(255,215,0,0.25); -fx-cursor: hand; -fx-font-size: 22px;" +
                "-fx-padding: 2 8 2 8; -fx-background-radius: 8;" +
                "-fx-border-color: #FFD700; -fx-border-width: 2; -fx-border-radius: 8;";

        onlineSideWhiteBtn = new Button("\u265A"); // ♚ white king
        onlineSideBlackBtn = new Button("\u2654"); // ♔ black king
        onlineSideWhiteBtn.setStyle(sideBase + "-fx-text-fill: white;");
        onlineSideBlackBtn.setStyle(sideBase + "-fx-text-fill: black;");

        onlineSideWhiteBtn.setOnAction(e -> {
            onlineSelectedSide = 1;
            onlineSideWhiteBtn.setStyle(sideActiveStyle + "-fx-text-fill: white;");
            onlineSideBlackBtn.setStyle(sideBase + "-fx-text-fill: black;");
        });
        onlineSideBlackBtn.setOnAction(e -> {
            onlineSelectedSide = 2;
            onlineSideBlackBtn.setStyle(sideActiveStyle + "-fx-text-fill: black;");
            onlineSideWhiteBtn.setStyle(sideBase + "-fx-text-fill: white;");
        });

        Label playAsLabel = new Label("Play as —   ");
        playAsLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #FFD700;");

        HBox sideSelector = new HBox(10, playAsLabel, onlineSideWhiteBtn, onlineSideBlackBtn);
        sideSelector.setAlignment(Pos.CENTER);

        // ── Time control (reuse MenuUtils section) ────────────────────────
        VBox timeSection = MenuUtils.createTimeSection();
        HBox timeOptionsBox = (HBox) timeSection.getChildren().get(1);
        for (var col : timeOptionsBox.getChildren()) {
            for (var node : ((VBox) col).getChildren()) {
                Button btn = (Button) node;
                btn.setOnAction(e -> {
                    if (onlineSelectedTimeButton != null)
                        onlineSelectedTimeButton.setStyle(MenuUtils.getUnselectedTimeStyle());
                    btn.setStyle(MenuUtils.getSelectedTimeStyle());
                    onlineSelectedTimeButton = btn;
                });
            }
        }

        // ── Online friends list ───────────────────────────────────────────
        Label friendsTitle = new Label("Online Friends");
        friendsTitle.setStyle(
                "-fx-font-size: 17px; -fx-font-weight: bold;" +
                        "-fx-font-family: 'Times New Roman'; -fx-text-fill: #FFD700;"
        );

        VBox friendListBox = new VBox(10);
        friendListBox.setAlignment(Pos.TOP_CENTER);

        // Fetch online friends from server on a background thread, then populate
        new Thread(() -> {
            try {
                oos.writeObject("request friend list");
                @SuppressWarnings("unchecked")
                ArrayList<String> friends = (ArrayList<String>) ois.readObject();

                oos.writeObject("request online player list");
                @SuppressWarnings("unchecked")
//                ConcurrentHashMap<String, ?> onlineMap =
//                        (ConcurrentHashMap<String, ?>) ois.readObject();
                ArrayList<String> onlines = (ArrayList<String>) ois.readObject();

                ArrayList<String> onlineFriends = new ArrayList<>(friends);
                onlineFriends.retainAll(onlines);

                Platform.runLater(() -> {
                    friendListBox.getChildren().clear();
                    if (onlineFriends.isEmpty()) {
                        Label none = new Label("No friends are online right now");
                        none.setStyle("-fx-font-size: 13px; -fx-font-family: 'Times New Roman';" +
                                "-fx-text-fill: #aaaaaa; -fx-font-style: italic;");
                        friendListBox.getChildren().add(none);
                    } else {
                        for (String friendName : onlineFriends) {
                            Label nameLabel = new Label("\u265F  " + friendName);
                            nameLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;" +
                                    "-fx-font-family: 'Times New Roman'; -fx-text-fill: white;");
                            nameLabel.setMinWidth(180);

                            Button challengeBtn = new Button("\u2694 Challenge");
                            challengeBtn.setStyle(
                                    "-fx-background-color: rgba(46,125,50,0.8); -fx-text-fill: white;" +
                                            "-fx-font-size: 13px; -fx-font-weight: bold;" +
                                            "-fx-font-family: 'Times New Roman'; -fx-background-radius: 8;" +
                                            "-fx-border-color: #4caf50; -fx-border-radius: 8; -fx-border-width: 1;" +
                                            "-fx-cursor: hand; -fx-padding: 5 12 5 12;"
                            );
                            challengeBtn.setOnAction(ev -> {
                                playClickSound();
                                sendChallenge(friendName);
                            });

                            HBox row = new HBox(16, nameLabel, challengeBtn);
                            row.setAlignment(Pos.CENTER_LEFT);
                            row.setStyle(
                                    "-fx-background-color: rgba(255,255,255,0.05);" +
                                            "-fx-background-radius: 8; -fx-border-color: rgba(255,215,0,0.2);" +
                                            "-fx-border-radius: 8; -fx-border-width: 1; -fx-padding: 8 14 8 14;"
                            );
                            friendListBox.getChildren().add(row);
                        }
                    }
                });
            } catch (Exception ex) {
                System.out.println(ex.getMessage());
                Platform.runLater(() ->
                        MenuUtils.showErrorPopup(errorPopup, "Server error", rootLayout.getScene().getWindow())
                );
            }
        }).start();

        ScrollPane friendsScroll = new ScrollPane(friendListBox);
        friendsScroll.setFitToWidth(true);
        friendsScroll.setPrefHeight(200);
        friendsScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;" +
                "-fx-border-color: transparent;");

        // ── Card ──────────────────────────────────────────────────────────
        String cardStyle =
                "-fx-background-color: linear-gradient(to bottom, #0a2a4a 0%, #1a5a8a 50%, #0a2a4a 100%);" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: linear-gradient(to bottom, #181717 0%, #b3b0b0 50%, #181717 100%);" +
                        "-fx-border-width: 3; -fx-border-radius: 15;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 15, 0, 0, 5); -fx-padding: 20 30 20 30;";

        VBox card = new VBox(18);
        card.setAlignment(Pos.TOP_CENTER);
        card.setStyle(cardStyle);
        card.setMaxWidth(500);
        card.getChildren().addAll(sideSelector, timeSection, friendDivider(), friendsTitle, friendsScroll);

        VBox centerWrapper = new VBox(card);
        centerWrapper.setAlignment(Pos.CENTER);
        centerWrapper.setPadding(new Insets(15, 60, 15, 60));

        BorderPane content = new BorderPane();
        content.setTop(topBar);
        content.setCenter(centerWrapper);
        rootLayout.setCenter(content);
        rootLayout.setTop(null);
        rootLayout.setBottom(null);
    }

    /** Called when the user taps "Challenge" next to an online friend. */
    private void sendChallenge(String opponentName) {
        if (onlineSelectedSide == 0) {
            MenuUtils.showErrorPopup(errorPopup, "Choose your side first", rootLayout.getScene().getWindow());
            return;
        }
        if (onlineSelectedTimeButton == null) {
            MenuUtils.showErrorPopup(errorPopup, "Choose a time control", rootLayout.getScene().getWindow());
            return;
        }
        String sideStr  = (onlineSelectedSide == 1) ? "white" : "black";
        String timeText = onlineSelectedTimeButton.getText();

        // Stop menu listener before we block on the server response
        stopServerListener();

        new Thread(() -> {
            try {
                // Include time in challenge so server can relay it to opponent
                oos.writeObject("challenge_to_game " + opponentName + " " + sideStr + " " + timeText + " " + currentUsername);
                String resp = (String) ois.readObject();
                Platform.runLater(() -> {
                    if (resp.startsWith("accepted")) {
                        boolean iAmWhite = (onlineSelectedSide == 1);
//                        OnlineGame game = new OnlineGame(timeText, currentUsername, opponentName,
//                                iAmWhite, socket, oos, ois);
                        OnlineGame game = new OnlineGame(iAmWhite, oos, ois);
                        game.setGameControlListener(this);
                        rootLayout.setCenter(game.getMainLayout());
                    } else {
                        // Challenge declined — resume listening for other events
                        startServerListener();
                        MenuUtils.showErrorPopup(errorPopup, opponentName + " declined the challenge",
                                rootLayout.getScene().getWindow());
                    }
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    startServerListener();
                    MenuUtils.showErrorPopup(errorPopup, "Server error", rootLayout.getScene().getWindow());
                });
            }
        }).start();
    }

    // ------------------------------------------------------------------
    // New Game Setup (offline)
    // ------------------------------------------------------------------

    private void showOfflineGameSelectionMenu() {
        MenuUtils.applyBackgroundStyle(rootLayout);

        Button backBtn = MenuUtils.createBackButton();
        Button mainMenuBtn = MenuUtils.createMainMenuButton();
        backBtn.setOnAction(e -> {
            playClickSound();
            unselectGameOptions();
            showGameSelectionMenu();
        });
        mainMenuBtn.setOnAction(e -> {
            playClickSound();
            showMainMenu();
        });
        HBox topBar = MenuUtils.createTopBar(backBtn, mainMenuBtn);

        // ── Create centerBox FIRST so it can be used in lambdas ─────────
        VBox centerBox = new VBox(30);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setMaxWidth(600);
        centerBox.setPadding(new Insets(20, 0, 20, 0));

        // ── Game mode toggle ──────────────────────────────────────────
        Button multiplayerBtn = MenuUtils.createGameModeButton("Multiplayer", true);
        Button computerBtn = MenuUtils.createGameModeButton("VS Computer", false);

        multiplayerBtn.setOnAction(e -> {
            playClickSound();
            MenuUtils.setGameModeSelected(multiplayerBtn, computerBtn);
            showMultiplayerMode(centerBox);
            selectedGameMode = "multiplayer";
        });
        computerBtn.setOnAction(e -> {
            playClickSound();
            MenuUtils.setGameModeSelected(computerBtn, multiplayerBtn);
            showComputerMode(centerBox);
            selectedGameMode = "computer";
        });

        HBox gameModeBox = new HBox(0);
        gameModeBox.setAlignment(Pos.CENTER);
        gameModeBox.getChildren().addAll(multiplayerBtn, computerBtn);

        // ── Player section (multiplayer) ─────────────────────────────────
        PlayerSectionResult ps = MenuUtils.createMultiplayerSection();
        whitePlayerNameField = ps.whiteNameField;
        blackPlayerNameField = ps.blackNameField;
        whitePlayerTypeGroup = ps.whiteTypeGroup;
        blackPlayerTypeGroup = ps.blackTypeGroup;

        // ── Time control (multiplayer) ──────────────────────────────────
        VBox timeSection = MenuUtils.createTimeSection();
        // Wire time buttons
        HBox timeOptionsBox = (HBox) ((VBox) timeSection).getChildren().get(1);
        for (var col : timeOptionsBox.getChildren()) {
            for (var node : ((VBox) col).getChildren()) {
                Button btn = (Button) node;
                btn.setOnAction(e -> {
                    if (selectedTimeButton != null)
                        selectedTimeButton.setStyle(MenuUtils.getUnselectedTimeStyle());
                    btn.setStyle(MenuUtils.getSelectedTimeStyle());
                    selectedTimeButton = btn;
                });
            }
        }

        // ── Bot selection section (computer) ────────────────────────────
        VBox botSelectionSection = createBotSelectionSection();
        botSelectionSection.setVisible(false); // initially hidden

        // ── Start button ──────────────────────────────────────────────
        Button startBtn = MenuUtils.createMenuButton("Start Game", 180, 40);
        startBtn.setOnAction(e -> {
            playClickSound();
            startNewGame();
        });

        // Add all to centerBox
        centerBox.getChildren().addAll(gameModeBox, ps.section, timeSection, botSelectionSection, startBtn);

        BorderPane newGameContent = new BorderPane();
        newGameContent.setTop(topBar);
        newGameContent.setCenter(new BorderPane(centerBox));
        rootLayout.setCenter(newGameContent);

        // Default to multiplayer mode visible
        showMultiplayerMode(centerBox);
    }

    /**
     * Switches the centerBox to show multiplayer fields
     */
    private void showMultiplayerMode(VBox centerBox) {
        Node playerSection = centerBox.getChildren().get(1);
        Node timeSection = centerBox.getChildren().get(2);
        Node botSection = centerBox.getChildren().get(3);

        playerSection.setVisible(true);
        playerSection.setManaged(true);
        timeSection.setVisible(true);
        timeSection.setManaged(true);
        botSection.setVisible(false);
        botSection.setManaged(false);

        // reset bot selection
        if (selectedBotButton != null) {
            Circle prevRing = (Circle) selectedBotButton.getProperties().get("ring");
            if (prevRing != null)
                prevRing.setVisible(false);
            selectedBotButton = null;
        }

        // reset compside selection
        selectedSideWhiteBtn.setStyle(sideBase + "-fx-text-fill: white;");
        selectedSideBlackBtn.setStyle(sideBase + "-fx-text-fill: black;");
        compSelectedSide  = 0;
    }

    /**
     * Switches the centerBox to show computer bot selection
     */
    private void showComputerMode(VBox centerBox) {
        Node playerSection = centerBox.getChildren().get(1);
        Node timeSection = centerBox.getChildren().get(2);
        Node botSection = centerBox.getChildren().get(3);

        playerSection.setVisible(false);
        playerSection.setManaged(false);
        timeSection.setVisible(false);
        timeSection.setManaged(false);
        botSection.setVisible(true);
        botSection.setManaged(true);

        // Deselect any time button
        selectedTimeButton = null;
        resetTimeButtonStyles(centerBox);
        whitePlayerNameField.setText("");
        blackPlayerNameField.setText("");
    }

    /**
     * Resets all time button styles to unselected
     */
    private void resetTimeButtonStyles(VBox centerBox) {
        Node timeSection = centerBox.getChildren().get(2);
        if (timeSection instanceof VBox) {
            for (Node child : ((VBox) timeSection).getChildren()) {
                if (child instanceof HBox) {
                    for (Node col : ((HBox) child).getChildren()) {
                        if (col instanceof VBox) {
                            for (Node btnNode : ((VBox) col).getChildren()) {
                                if (btnNode instanceof Button) {
                                    ((Button) btnNode).setStyle(MenuUtils.getUnselectedTimeStyle());
                                }
                            }
                        }
                    }
                }
            }
        }
    }


    // ── GLOBAL FIELD (add at top of your class) ──────────────────────────
//    private int selectedSide = 0; // 0 = not chosen, 1 = white, 2 = black


// ─────────────────────────────────────────────────────────────────────

    private final String sideBase = "-fx-background-color: transparent; -fx-cursor: hand; -fx-font-size: 22px;" +
            "-fx-padding: 2 8 2 8; -fx-background-radius: 8;" +
            "-fx-border-width: 2; -fx-border-radius: 8;  -fx-border-color: transparent;";

    private VBox createBotSelectionSection() {
        VBox section = new VBox(10);  // reduced from 20
        section.setPrefWidth(500);
//        section.setPrefHeight(500);   // reduced from 300
        section.setMaxWidth(500);
//        section.setMaxHeight(500);    // reduced from 300
        section.setAlignment(Pos.CENTER);
        section.setStyle(
                "-fx-padding: 12;" +           // reduced from 20 34495E
//                        "-fx-background-color: linear-gradient(to bottom, #8B4513 0%, #B08100 50%, #654321 100%);" +
//                        "-fx-background-color: linear-gradient(to bottom, #2C3E50 0%, #929292 100%);" +
                        "-fx-background-color: linear-gradient(to bottom, #0a2a4a 0%, #1a5a8a 50%, #0a2a4a 100%);" +
                        "-fx-background-radius: 15;" +
//                        "-fx-border-color: linear-gradient(to bottom, #D4AF37, #654321);" +
//                        "-fx-border-color: linear-gradient(to bottom, #D4AF37, #654321);" +
                        "-fx-border-color: linear-gradient(to bottom, #181717 0%, #b3b0b0 50%, #181717 100%);" +
                        "-fx-border-width: 3;" +
                        "-fx-border-radius: 15;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 15, 0, 0, 5);"
        );

        // Title
        Label title = new Label("Choose Your Opponent");
        title.setStyle(
                "-fx-font-size: 20px;" +       // reduced from 24
                        "-fx-font-weight: bold;" +
                        "-fx-font-family: 'Times New Roman';" +
                        "-fx-text-fill: linear-gradient(to bottom, #FFD700, #B8860B);" +
                        "-fx-effect: dropshadow(gaussian, #8B0000, 5, 0, 0, 2);" +
                        "-fx-padding: 0 0 4 0;"        // reduced from 10
        );

        // ── Play as selector ─────────────────────────────────────────────
        HBox sideSelector = new HBox(10);
        sideSelector.setAlignment(Pos.CENTER);

        Label playAsLabel = new Label("Play as-   ");
        playAsLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #FFD700;");

        String sideActive = "-fx-background-color: rgba(255,215,0,0.25); -fx-cursor: hand; -fx-font-size: 22px;" +
                "-fx-padding: 2 8 2 8; -fx-background-radius: 8;" +
                "-fx-border-color: #FFD700; -fx-border-width: 2; -fx-border-radius: 8;";

        selectedSideWhiteBtn = new Button("♚");
        selectedSideBlackBtn = new Button("♔");

        selectedSideWhiteBtn.setStyle(sideBase + "-fx-text-fill: white;");
        selectedSideBlackBtn.setStyle(sideBase + "-fx-text-fill: black;");

        selectedSideWhiteBtn.setOnAction(e -> {
            compSelectedSide = 1;
            selectedSideWhiteBtn.setStyle(sideActive + "-fx-text-fill: white;");
            selectedSideBlackBtn.setStyle(sideBase + "-fx-text-fill: black;");
        });
        selectedSideBlackBtn.setOnAction(e -> {
            compSelectedSide = 2;
            selectedSideBlackBtn.setStyle(sideActive + "-fx-text-fill: black;");
            selectedSideWhiteBtn.setStyle(sideBase + "-fx-text-fill: white;");
        });

        sideSelector.getChildren().addAll(playAsLabel, selectedSideWhiteBtn, selectedSideBlackBtn);
        section.getChildren().addAll(sideSelector, title);
        // ─────────────────────────────────────────────────────────────────

        // Bot rows with fading dividers between them
        HBox row1 = createBotRow("Beginner", new int[]{800, 1000, 1200});
        HBox row2 = createBotRow("Mediate", new int[]{1400, 1600, 1800});
        HBox row3 = createBotRow("Advanced", new int[]{2100, 2400, 2700});
        HBox row4 = createUnbeatableRow();

        section.getChildren().addAll(
                row1, createFadingDivider(),
                row2, createFadingDivider(),
                row3, createFadingDivider(),
                row4
        );

        return section;
    }

    /**
     * Thin horizontal line that fades to transparent at both ends.
     */
    private Region createFadingDivider() {
        Region line = new Region();
        line.setPrefHeight(1);
        line.setMaxHeight(1);
        line.setMaxWidth(460);
        line.setStyle(
                "-fx-background-color: linear-gradient(" +
                        "to right, transparent 0%, #FFD700 20%, #FFD700 80%, transparent 100%);" +
                        "-fx-opacity: 0.4;"
        );
        return line;
    }

    private HBox createBotRow(String levelName, int[] elos) {
        HBox row = new HBox(20);
        row.setAlignment(Pos.CENTER);

        Label levelLabel = new Label(levelName);
        levelLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #FFD700;");
        levelLabel.setPrefWidth(90);  // fixed width so all rows align consistently
        row.getChildren().add(levelLabel);

        int baseIndex;
        if (elos[0] == 800) baseIndex = 1;
        else if (elos[0] == 1400) baseIndex = 4;
        else if (elos[0] == 2100) baseIndex = 7;
        else baseIndex = 1;

        for (int i = 0; i < elos.length; i++) {
            int elo = elos[i];

            VBox botBox = new VBox(3);   // reduced spacing from 5
            botBox.setAlignment(Pos.CENTER);

            ImageView imageView = new ImageView(botImages[baseIndex + i - 1]);
            imageView.setFitWidth(50);   // slightly smaller to save height
            imageView.setFitHeight(50);
            imageView.setPreserveRatio(true);
            Circle clip = new Circle(25, 25, 25);
            imageView.setClip(clip);

            StackPane graphicContainer = new StackPane();
            graphicContainer.setPrefSize(60, 60);
            graphicContainer.getChildren().add(imageView);

            Circle selectionRing = new Circle(28);
            selectionRing.setFill(Color.TRANSPARENT);
            selectionRing.setStroke(Color.LIME);
            selectionRing.setStrokeWidth(3);
            selectionRing.setVisible(false);
            graphicContainer.getChildren().add(selectionRing);

            Button profileButton = new Button();
            profileButton.setGraphic(graphicContainer);
            profileButton.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
            profileButton.getProperties().put("ring", selectionRing);
            profileButton.getProperties().put("elo", elo);
            profileButton.setUserData(elo);

            Label eloLabel = new Label(String.valueOf(elo));
//            eloLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: white;");
//            eloLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: white; -fx-font-weight: bold;");
            eloLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Arial Black';");

            botBox.getChildren().addAll(profileButton, eloLabel);

            profileButton.setOnAction(e -> {
                if (selectedBotButton != null) {
                    Circle prevRing = (Circle) selectedBotButton.getProperties().get("ring");
                    if (prevRing != null) prevRing.setVisible(false);
                }
                selectionRing.setVisible(true);
                selectedBotButton = profileButton;
            });

            row.getChildren().add(botBox);
        }
        return row;
    }

    private HBox createUnbeatableRow() {
        HBox row = new HBox(20);
        row.setAlignment(Pos.CENTER);

        // Fixed-width label matching the other rows' label width
        Label levelLabel = new Label("The UNBEATABLE");
        levelLabel.setStyle(
                "-fx-font-size: 14px;" +       // matched to other rows
                        "-fx-font-weight: bold;" +
                        "-fx-font-family: 'Arial Black';" +
                        "-fx-text-fill: linear-gradient(to bottom, #FFD700, #FF8C00);" +
                        "-fx-effect: dropshadow(gaussian, #8B0000, 3, 0, 0, 1);"
        );
        levelLabel.setPrefWidth(150);           // same fixed width as other rows → aligns bot image
        row.getChildren().add(levelLabel);


        ImageView imageView = new ImageView(botImages[9]);
        imageView.setFitWidth(60);    // kept original larger size
        imageView.setFitHeight(60);
        imageView.setPreserveRatio(true);
        Circle clip = new Circle(30, 30, 30);
        imageView.setClip(clip);

        StackPane graphicContainer = new StackPane();
        graphicContainer.setPrefSize(70, 70);
        graphicContainer.getChildren().add(imageView);

        Circle selectionRing = new Circle(32);
        selectionRing.setFill(Color.TRANSPARENT);
        selectionRing.setStroke(Color.LIME);
        selectionRing.setStrokeWidth(3);
        selectionRing.setVisible(false);
        graphicContainer.getChildren().add(selectionRing);

        Button profileButton = new Button();
        profileButton.setGraphic(graphicContainer);
        profileButton.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
        profileButton.getProperties().put("ring", selectionRing);
        profileButton.setUserData("∞");  // Store infinity symbol in userData


        VBox botBox = new VBox(3);
        botBox.setAlignment(Pos.CENTER);
        botBox.getChildren().add(profileButton);

        profileButton.setOnAction(e -> {
            if (selectedBotButton != null) {
                Circle prevRing = (Circle) selectedBotButton.getProperties().get("ring");
                if (prevRing != null) prevRing.setVisible(false);
            }
            selectionRing.setVisible(true);
            selectedBotButton = profileButton;
        });

        // Pad two empty slots so the single bot sits in the middle position
        Region leftPad = new Region();
        leftPad.setPrefWidth(10);
        Region rightPad = new Region();
        rightPad.setPrefWidth(70);
        row.getChildren().addAll(leftPad, botBox, rightPad);

        return row;
    }

    // ------------------------------------------------------------------
    // Settings
    // ------------------------------------------------------------------
    private void showSettings() {
        MenuUtils.applyBackgroundStyle(rootLayout);

        // ── Top bar ───────────────────────────────────────────────────────
        Button backBtn = MenuUtils.createBackButton();
        Button mainMenuBtn = MenuUtils.createMainMenuButton();
        backBtn.setOnAction(e -> {
            playClickSound();
            showMainMenu();
        });
        mainMenuBtn.setOnAction(e -> {
            playClickSound();
            showMainMenu();
        });
        HBox topBar = MenuUtils.createTopBar(backBtn, mainMenuBtn);

        // ── Settings card ─────────────────────────────────────────────────
        VBox card = MenuUtils.createSettingsContainer();
        Label title = MenuUtils.createSettingsTitle();

        // ── Sound ─────────────────────────────────────────────────────────
        Button soundOn = MenuUtils.createSettingYesButton(soundEnabled);
        Button soundOff = MenuUtils.createSettingNoButton(!soundEnabled);

        soundOn.setOnAction(e -> {
            soundEnabled = true;
            soundOn.setStyle(MenuUtils.settingActiveStyle("#2e7d32"));   // expose or inline
            soundOff.setStyle(MenuUtils.settingInactiveStyle());
        });
        soundOff.setOnAction(e -> {
            soundEnabled = false;
            soundOff.setStyle(MenuUtils.settingActiveStyle("#7d2e2e"));
            soundOn.setStyle(MenuUtils.settingInactiveStyle());
        });

        HBox soundRow = MenuUtils.createSettingRow("🔊", "Sound", soundOn, soundOff);

        // ── Flip Board ────────────────────────────────────────────────────
        Button flipOn = MenuUtils.createSettingYesButton(isBoardFlip);
        Button flipOff = MenuUtils.createSettingNoButton(!isBoardFlip);

        flipOn.setOnAction(e -> {
            isBoardFlip = true;
            flipOn.setStyle(MenuUtils.settingActiveStyle("#2e7d32"));
            flipOff.setStyle(MenuUtils.settingInactiveStyle());
        });
        flipOff.setOnAction(e -> {
            isBoardFlip = false;
            flipOff.setStyle(MenuUtils.settingActiveStyle("#7d2e2e"));
            flipOn.setStyle(MenuUtils.settingInactiveStyle());
        });

        HBox flipRow = MenuUtils.createSettingRow("🔄", "Flip Board", flipOn, flipOff);

        // ── Highlight Last Move ───────────────────────────────────────────
        Button hlOn = MenuUtils.createSettingYesButton(highlightLastMove);
        Button hlOff = MenuUtils.createSettingNoButton(!highlightLastMove);

        hlOn.setOnAction(e -> {
            highlightLastMove = true;
            hlOn.setStyle(MenuUtils.settingActiveStyle("#2e7d32"));
            hlOff.setStyle(MenuUtils.settingInactiveStyle());
        });
        hlOff.setOnAction(e -> {
            highlightLastMove = false;
            hlOff.setStyle(MenuUtils.settingActiveStyle("#7d2e2e"));
            hlOn.setStyle(MenuUtils.settingInactiveStyle());
        });

        HBox hlRow = MenuUtils.createSettingRow("✨", "Highlight Last Move", hlOn, hlOff);

        // ── Change Theme ──────────────────────────────────────────────────
        Button themeBtn = MenuUtils.createSettingActionButton("🎨", "Change Theme");
        themeBtn.setOnAction(e -> { /* TODO */ });

        HBox themeRow = new HBox();
        themeRow.setAlignment(Pos.CENTER);
        themeRow.getChildren().add(themeBtn);

        // ── Assemble card ─────────────────────────────────────────────────
        card.getChildren().addAll(
                title,
                MenuUtils.createSettingsDivider(),
                soundRow,
                MenuUtils.createSettingsDivider(),
                flipRow,
                MenuUtils.createSettingsDivider(),
                hlRow,
                MenuUtils.createSettingsDivider(),
                themeRow
        );

        // ── Center in screen ─────────────────────────────────────────────
        BorderPane content = new BorderPane();
        content.setTop(topBar);
        content.setCenter(card);

        rootLayout.setCenter(content);
        rootLayout.setTop(null);
        rootLayout.setBottom(null);
    }

    // ------------------------------------------------------------------
    // Rulebook
    // ------------------------------------------------------------------

    private void showRulebook() {
        MenuUtils.applyBackgroundStyle(rootLayout);

        Button backBtn = MenuUtils.createBackButton();
        Button mainMenuBtn = MenuUtils.createMainMenuButton();
        backBtn.setOnAction(e -> {
            playClickSound();
            showMainMenu();
        });
        mainMenuBtn.setOnAction(e -> {
            playClickSound();
            showMainMenu();
        });
        HBox topBar = MenuUtils.createTopBar(backBtn, mainMenuBtn);

        StackPane topContainer = MenuUtils.createTopContainer(topBar, "CHESS RULEBOOK",
                "-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: white;" +
                        "-fx-effect: dropshadow(gaussian, black, 5, 0, 0, 3);");

        String optStyle = MenuUtils.getRulebookOptionButtonStyle();
        String hoverStyle = optStyle +
                "-fx-background-color: linear-gradient(to bottom, #5A5A5A 0%, #3A3A3A 100%);" +
                "-fx-scale-x: 1.05; -fx-scale-y: 1.05;";

        Button moveRulesBtn = MenuUtils.createMenuButton("Move Rules", 300, 60);
        Button gameplayRulesBtn = MenuUtils.createMenuButton("Gameplay Rules", 300, 60);
        Button endGameBtn = MenuUtils.createMenuButton("END GAME Rules", 300, 60);

        for (Button btn : new Button[]{moveRulesBtn, gameplayRulesBtn, endGameBtn}) {
            btn.setStyle(optStyle);
            btn.setOnMouseEntered(e -> {
//                playHoverSound();
                btn.setStyle(hoverStyle);
            });
            btn.setOnMouseExited(e -> btn.setStyle(optStyle));
        }

        moveRulesBtn.setOnAction(e -> {
            playClickSound();
            showRulebookPages("moverules");
        });
        gameplayRulesBtn.setOnAction(e -> {
            playClickSound();
            showRulebookPages("gameplayrules");
        });
        endGameBtn.setOnAction(e -> {
            playClickSound();
            showRulebookPages("endgamerules");
        });

        Label selectLabel = new Label("Select Rulebook Category");
        selectLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;" +
                "-fx-effect: dropshadow(gaussian, black, 3, 0, 0, 2);");

        VBox optionsBox = new VBox(30);
        optionsBox.setAlignment(Pos.CENTER);
        optionsBox.setPadding(new Insets(50));
        optionsBox.getChildren().addAll(selectLabel, moveRulesBtn, gameplayRulesBtn, endGameBtn);

        BorderPane rulebookContent = new BorderPane();
        rulebookContent.setTop(topContainer);
        rulebookContent.setCenter(optionsBox);
        rootLayout.setCenter(rulebookContent);
    }

    private void showRulebookPages(String folderName) {
        MenuUtils.applyBackgroundStyle(rootLayout);

        Button backBtn = MenuUtils.createBackButton();
        Button mainMenuBtn = MenuUtils.createMainMenuButton();
        backBtn.setOnAction(e -> {
            playClickSound();
            showRulebook();
        });
        mainMenuBtn.setOnAction(e -> {
            playClickSound();
            showMainMenu();
        });
        HBox topBar = MenuUtils.createTopBar(backBtn, mainMenuBtn);

        String displayTitle = switch (folderName) {
            case "moverules" -> "MOVE RULES";
            case "gameplayrules" -> "GAMEPLAY RULES";
            case "endgamerules" -> "END GAME RULES";
            default -> folderName.toUpperCase();
        };
        StackPane topContainer = MenuUtils.createTopContainer(topBar, displayTitle,
                "-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: white;" +
                        "-fx-effect: dropshadow(gaussian, black, 5, 0, 0, 3);");

        int totalPages = folderName.equals("endgamerules") ? 4 : 7;
        int[] currentPage = {0};

        // MenuUtils creates all the view components
        ImageView imageView = MenuUtils.createRulebookImageView();
        Label pageIndicator = MenuUtils.createPageIndicatorLabel();

        Button prevButton = new Button("◀ PREVIOUS");
        Button nextButton = new Button("NEXT ▶");
        prevButton.setStyle(MenuUtils.getRulebookNavButtonStyle());
        nextButton.setStyle(MenuUtils.getRulebookNavButtonStyle());

        // Load first page
        MenuUtils.loadRulebookImage(imageView,
                getClass().getResource("/rulebook/" + folderName + "/page1.png").toExternalForm());

        // MainFX owns the page-flip logic
        Runnable refresh = () -> {
            prevButton.setVisible(currentPage[0] > 0);
            prevButton.setManaged(currentPage[0] > 0);
            nextButton.setVisible(currentPage[0] < totalPages - 1);
            nextButton.setManaged(currentPage[0] < totalPages - 1);
            pageIndicator.setText("Page " + (currentPage[0] + 1) + " of " + totalPages);
        };

        prevButton.setOnAction(e -> {
            playPageSound();
            if (currentPage[0] > 0) {
                currentPage[0]--;
                MenuUtils.loadRulebookImage(imageView, getClass()
                        .getResource("/rulebook/" + folderName + "/page" + (currentPage[0] + 1) + ".png")
                        .toExternalForm());
                refresh.run();
            }
        });
        nextButton.setOnAction(e -> {
            playPageSound();
            if (currentPage[0] < totalPages - 1) {
                currentPage[0]++;
                MenuUtils.loadRulebookImage(imageView, getClass()
                        .getResource("/rulebook/" + folderName + "/page" + (currentPage[0] + 1) + ".png")
                        .toExternalForm());
                refresh.run();
            }
        });

        refresh.run();

        HBox navBox = MenuUtils.createRulebookNavBox(prevButton, pageIndicator, nextButton);

        VBox centerContainer = new VBox();
        centerContainer.setAlignment(Pos.CENTER);
        centerContainer.getChildren().add(imageView);

        BorderPane content = new BorderPane();
        content.setTop(topContainer);
        content.setCenter(centerContainer);
        content.setBottom(navBox);
        rootLayout.setCenter(content);
    }

    // ------------------------------------------------------------------
    // About Us
    // ------------------------------------------------------------------

    private void showAboutUs() {
        MenuUtils.applyBackgroundStyle(rootLayout);

        Button backBtn = MenuUtils.createBackButton();
        Button mainMenuBtn = MenuUtils.createMainMenuButton();
        backBtn.setOnAction(e -> {
            playClickSound();
            showMainMenu();
        });
        mainMenuBtn.setOnAction(e -> {
            playClickSound();
            showMainMenu();
        });
        HBox topBar = MenuUtils.createTopBar(backBtn, mainMenuBtn);

        Label topTitle = new Label("ABOUT US");
        topTitle.setStyle(
                "-fx-font-size: 38px; -fx-font-weight: bold; -fx-font-family: 'Times New Roman';" +
                        "-fx-text-fill: gold; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 10, 0, 0, 5);"
        );

        BorderPane topSection = new BorderPane();
        topSection.setTop(topBar);
        topSection.setCenter(topTitle);
        BorderPane.setAlignment(topTitle, Pos.CENTER);
        topSection.setPadding(new Insets(0, 0, 20, 0));

        ImageView frameImage = new ImageView();
        try {
            frameImage.setImage(new Image(getClass().getResource("/images/aboutUs.jpg").toExternalForm()));
            frameImage.setPreserveRatio(true);
            frameImage.setFitWidth(1100);
            frameImage.setFitHeight(613);
        } catch (Exception ignored) {
        }

        Label titleLabel = new Label("CSE 108 Project");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #333;");

        Label descLabel = new Label(
                "              BUET              \n" +
                        "(Bangladesh University of Engineering and Technology) \n Level-I  Term-II\n"
        );
        descLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #333;");
        descLabel.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        VBox textSection = new VBox(0);
        textSection.setAlignment(Pos.CENTER);
        textSection.getChildren().addAll(titleLabel, descLabel);

        // MenuUtils creates the team member cards
        VBox member1 = MenuUtils.createTeamMember(
                PreLoad.MEMBER_1.getUrl(), "SIFAT", "2405008");
        VBox member2 = MenuUtils.createTeamMember(
                PreLoad.MEMBER_2.getUrl(), "TAMIM", "2405003");
        VBox member3 = MenuUtils.createTeamMember(
                PreLoad.MEMBER_3.getUrl(), "ARK", "SUPERVISOR");
        member1.setPadding(new Insets(30, 0, 0, 0));
        member3.setPadding(new Insets(30, 0, 0, 0));

        HBox teamRow = new HBox(0);
        teamRow.setAlignment(Pos.CENTER);
        teamRow.getChildren().addAll(member1, member2, member3);

        Label teamTitle = new Label("Our Team");
        teamTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #333;");

        VBox teamSection = new VBox(10);
        teamSection.setAlignment(Pos.CENTER);
        teamSection.setPadding(new Insets(-10, 0, 0, 0));
        teamSection.getChildren().addAll(teamTitle, teamRow);

        VBox contentInsideFrame = new VBox(15);
        contentInsideFrame.setAlignment(Pos.CENTER);
        contentInsideFrame.setMaxWidth(750);
        contentInsideFrame.setPadding(new Insets(30));
        contentInsideFrame.getChildren().addAll(textSection, teamSection);

        javafx.scene.layout.StackPane contentContainer = new javafx.scene.layout.StackPane();
        contentContainer.setPadding(new Insets(20, 10, 20, 10));
        contentContainer.getChildren().addAll(frameImage, contentInsideFrame);

        BorderPane aboutContent = new BorderPane();
        aboutContent.setTop(topSection);
        aboutContent.setCenter(contentContainer);
        rootLayout.setCenter(aboutContent);
    }

    // ------------------------------------------------------------------
    // Game launch
    // ------------------------------------------------------------------

    private void startNewGame() {

        if (selectedGameMode.equals("computer")) {
            if (compSelectedSide == 0) {
                MenuUtils.showErrorPopup(errorPopup, "Select \"Play as\"", rootLayout.getScene().getWindow());
                return;
            }
            if (selectedBotButton == null) {
                MenuUtils.showErrorPopup(errorPopup, "Select an Opponent", rootLayout.getScene().getWindow());
                return;
            }

            // For normal bots with Elo rating
            int botELO;

            Object eloObj = selectedBotButton.getUserData();

            // Check what type of data it is
            if (eloObj instanceof Integer) {
                botELO = (Integer) eloObj;
            } else {
                botELO = -1;
            }

            int uciElo;
            int thinkTimeMs;

            switch (botELO) {
                // Beginner bots (below 1350 - use minimum Elo + time reduction)
                case 800:
                    uciElo = 1350;  // minimum allowed
                    thinkTimeMs = 20;
                    break;
                case 1000:
                    uciElo = 1350;  // minimum allowed
                    thinkTimeMs = 80;
                    break;
                case 1200:
                    uciElo = 1350;  // minimum allowed
                    thinkTimeMs = 160;
                    break;

                // Intermediate bots
                case 1400:
                    uciElo = 1400;
                    thinkTimeMs = 300;
                    break;
                case 1600:
                    uciElo = 1600;
                    thinkTimeMs = 400;
                    break;
                case 1800:
                    uciElo = 1800;
                    thinkTimeMs = 500;
                    break;

                // Advanced bots
                case 2100:
                    uciElo = 2100;
                    thinkTimeMs = 800;
                    break;
                case 2400:
                    uciElo = 2400;
                    thinkTimeMs = 1000;
                    break;
                case 2700:
                    uciElo = 2700;
                    thinkTimeMs = 1500;
                    break;
                // Unbeatable (∞)
                case -1:  // or whatever flag you use for unbeatable
                    uciElo = -1;  // special flag meaning "don't use UCI_Elo"
                    thinkTimeMs = 5000;  // 5 seconds thinking time
                    break;
                default:
                    uciElo = -100;
                    thinkTimeMs = -100;
                    break;
            }

            ComputerGame game = new ComputerGame(compSelectedSide == 1, uciElo, thinkTimeMs);
            game.setGameControlListener(this);
            rootLayout.setCenter(game.getMainLayout());
            unselectGameOptions();

        } else {

            if (selectedTimeButton == null) {
                MenuUtils.showErrorPopup(errorPopup, "Select Time Control", rootLayout.getScene().getWindow());
                return;
            }

            String whiteNamme = nameFormat(whitePlayerNameField.getText());
            String blackName = nameFormat(blackPlayerNameField.getText());


            if (blackName.length() < 3 || whiteNamme.length() < 3) {
                MenuUtils.showErrorPopup(errorPopup, "Name too Short", rootLayout.getScene().getWindow());
                return;
            } else if(blackName.length() > 25 || whiteNamme.length() > 25) {
                MenuUtils.showErrorPopup(errorPopup, "Name too Long", rootLayout.getScene().getWindow());
                return;
            }
            else{
                if (whiteNamme.equals(blackName)) {
                    MenuUtils.showErrorPopup(errorPopup, "Both Players can't have Same Name", rootLayout.getScene().getWindow());
                    return;
                }
                Player whitePlayer = new Player(whiteNamme);
                Player blackPlayer = new Player(blackName);

                if (((RadioButton) whitePlayerTypeGroup.getSelectedToggle()).getText().equals("New Player")) {
                    if (players.contains(whitePlayer)) {
                        MenuUtils.showErrorPopup(errorPopup, whiteNamme + " already Registered", rootLayout.getScene().getWindow());
                        return;
                    }

                    players.add(whitePlayer);
                } else {
                    int id = players.indexOf(whitePlayer);
                    if (id == -1) {
                        MenuUtils.showErrorPopup(errorPopup, whiteNamme + " is not registered", rootLayout.getScene().getWindow());
                        return;
                    }

                    whitePlayer = players.get(id);
                }

                if (((RadioButton) blackPlayerTypeGroup.getSelectedToggle()).getText().equals("New Player")) {
                    if (players.contains(blackPlayer)) {
                        MenuUtils.showErrorPopup(errorPopup, blackName + " already Registered", rootLayout.getScene().getWindow());
                        return;
                    }

                    players.add(blackPlayer);

                } else {
                    int id = players.indexOf(blackPlayer);
                    if (id == -1) {
                        MenuUtils.showErrorPopup(errorPopup, blackName + " is not registered", rootLayout.getScene().getWindow());
                        return;
                    }

                    blackPlayer = players.get(id);
                }


                MultiplayerGame game = new MultiplayerGame(
                        selectedTimeButton.getText(),
                        players, whitePlayer, blackPlayer
                );
                game.setGameControlListener(this);
                rootLayout.setCenter(game.getMainLayout());
                unselectGameOptions();
            }

        }
    }

    private void unselectGameOptions() {
        compSelectedSide = 0;
        selectedBotButton = null;
        selectedTimeButton = null;
        compSelectedSide = 0;
    }

    // ------------------------------------------------------------------
    // GameControlListener
    // ------------------------------------------------------------------

    @Override
    public void onGameExit(MultiplayerGame game) {
        showMainMenu();
    }

    @Override
    public void onGameSettings(MultiplayerGame game) {

    }

    @Override
    public void onGameSave(MultiplayerGame game) { /* TODO */ }

    @Override
    public void onGameExit(ComputerGame game) {
        showMainMenu();
    }

    @Override
    public void onGameSettings(ComputerGame game) { /* TODO */ }

    @Override
    public void onGameExit(OnlineGame game) {
        startServerListener();  // resume listening for new challenges
        showMainMenu();
    }

    @Override
    public void onGameSettings(OnlineGame game) { /* TODO */ }

    // ------------------------------------------------------------------
    // Name formatting utility
    // ------------------------------------------------------------------

    public static String nameFormat(String input) {
        if (input == null || input.isEmpty()) return input;
        String trimmed = input.trim();
        StringBuilder result = new StringBuilder();
        boolean capitalizeNext = true;
        boolean previousWasSpace = false;
        for (char c : trimmed.toCharArray()) {
            if (c == ' ') {
                if (!previousWasSpace) {
                    result.append(c);
                    previousWasSpace = true;
                }
                capitalizeNext = true;
            } else {
                result.append(capitalizeNext ? Character.toUpperCase(c) : Character.toLowerCase(c));
                capitalizeNext = false;
                previousWasSpace = false;
            }
        }
        return result.toString();
    }

    // ------------------------------------------------------------------
    // Launch
    // ------------------------------------------------------------------

    public static void main(String[] args) {
        launch(args);
    }
}

