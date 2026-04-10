package ControlFlow;

import Design.LeaderboardUtils;
import Design.MenuUtils;
import PlayerStats.Player;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;

/**
 * Leaderboard — ControlFlow package
 *
 * Singleton controller for the leaderboard screen.
 * The object is created exactly ONCE (when the app first needs it) and reused
 * on every subsequent visit.  The player list it displays is NOT cached — it
 * reads live from the ArrayList<Player> held by MainFX, so any updates made
 * during a game are always reflected when the user opens the leaderboard.
 *
 * Usage:
 *   Leaderboard lb = Leaderboard.getInstance();
 *   lb.show(rootLayout, players, onBackAction, onMainMenuAction);
 */
public class Leaderboard {

    // ------------------------------------------------------------------
    // Singleton
    // ------------------------------------------------------------------

    private static Leaderboard instance;

    private Leaderboard() { /* private — use getInstance() */ }

    public static Leaderboard getInstance() {
        if (instance == null) {
            instance = new Leaderboard();
        }
        return instance;
    }

    // ------------------------------------------------------------------
    // Public API
    // ------------------------------------------------------------------

    /**
     * Renders the leaderboard into {@code rootLayout}.
     *
     * @param rootLayout     the app's root BorderPane
     * @param players        live reference to the player list (read at call time)
     * @param onBack         action to run when the Back (←) button is clicked
     * @param onMainMenu     action to run when "Main Menu" is clicked
     */
    public void show(BorderPane rootLayout,
                     ArrayList<Player> players,
                     Runnable onBack,
                     Runnable onMainMenu) {

        // Apply shared background style (fixed missing argument)
        MenuUtils.applyBackgroundStyle(rootLayout);

        // ── Top navigation bar ──────────────────────────────────────────
        HBox topBar = new HBox();
        topBar.setPadding(new Insets(20, 20, 0, 20));
        topBar.setAlignment(Pos.CENTER_LEFT);

        Button backBtn = MenuUtils.createNavButton("←", 60, 30, true);
        backBtn.setOnAction(e -> onBack.run());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button mainMenuBtn = MenuUtils.createNavButton("Main Menu", 120, 40, false);
        mainMenuBtn.setOnAction(e -> onMainMenu.run());

        topBar.getChildren().addAll(backBtn, spacer, mainMenuBtn);

        // ── Centre content ───────────────────────────────────────────────
        VBox centerContent = new VBox(20);
        centerContent.setAlignment(Pos.TOP_CENTER);
        centerContent.setPadding(new Insets(0, 0, 10, 0));

        // Row 1 — title
        VBox titleRow = new VBox(LeaderboardUtils.createTitleLabel());
        titleRow.setAlignment(Pos.CENTER);

        // Row 2 — search bar
        Object[] searchResult = LeaderboardUtils.createSearchRow();
        HBox searchRow  = (HBox)     searchResult[0];
        TextField searchField = (TextField) searchResult[1];

        // Row 3 — leaderboard box
        VBox leaderboardBox = LeaderboardUtils.createLeaderboardBox();
        HBox headerRow      = LeaderboardUtils.createHeaderRow();
        VBox contentBox     = LeaderboardUtils.createContentBox();
        ScrollPane scrollPane = LeaderboardUtils.createScrollPane(contentBox);

        // Snapshot of original order for global-rank colouring
        ArrayList<Player> originalPlayers = new ArrayList<>(players);

        // Initial population
        LeaderboardUtils.updateLeaderboardContent(contentBox, players, originalPlayers);

        // Live search filter
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            String query = newVal.toLowerCase();
            ArrayList<Player> filtered = new ArrayList<>();
            for (Player p : players) {
                if (p.getUserName().toLowerCase().contains(query)) {
                    filtered.add(p);
                }
            }
            LeaderboardUtils.updateLeaderboardContent(contentBox, filtered, originalPlayers);
        });

        leaderboardBox.getChildren().addAll(headerRow, scrollPane);
        centerContent.getChildren().addAll(titleRow, searchRow, leaderboardBox);

        // ── Assemble ─────────────────────────────────────────────────────
        BorderPane leaderboardContent = new BorderPane();
        leaderboardContent.setTop(topBar);
        leaderboardContent.setCenter(centerContent);

        rootLayout.setCenter(leaderboardContent);
    }
}


//package ControlFlow;
//
//import Design.LeaderboardUtils;
//import Design.MenuUtils;
//import PlayerStats.Player;
//
//import javafx.geometry.Insets;
//import javafx.geometry.Pos;
//import javafx.scene.control.Button;
//import javafx.scene.control.ScrollPane;
//import javafx.scene.control.TextField;
//import javafx.scene.layout.BorderPane;
//import javafx.scene.layout.HBox;
//import javafx.scene.layout.Priority;
//import javafx.scene.layout.Region;
//import javafx.scene.layout.VBox;
//
//import java.util.ArrayList;
//
///**
// * Leaderboard — ControlFlow package
// *
// * Singleton controller for the leaderboard screen.
// * The object is created exactly ONCE (when the app first needs it) and reused
// * on every subsequent visit.  The player list it displays is NOT cached — it
// * reads live from the ArrayList<Player> held by MainFX, so any updates made
// * during a game are always reflected when the user opens the leaderboard.
// *
// * Usage:
// *   Leaderboard lb = Leaderboard.getInstance();
// *   lb.show(rootLayout, players, onBackAction, onMainMenuAction);
// */
//public class Leaderboard {
//
//    // ------------------------------------------------------------------
//    // Singleton
//    // ------------------------------------------------------------------
//
//    private static Leaderboard instance;
//
//    private Leaderboard() { /* private — use getInstance() */ }
//
//    public static Leaderboard getInstance() {
//        if (instance == null) {
//            instance = new Leaderboard();
//        }
//        return instance;
//    }
//
//    // ------------------------------------------------------------------
//    // Public API
//    // ------------------------------------------------------------------
//
//    /**
//     * Renders the leaderboard into {@code rootLayout}.
//     *
//     * @param rootLayout     the app's root BorderPane
//     * @param players        live reference to the player list (read at call time)
//     * @param onBack         action to run when the Back (←) button is clicked
//     * @param onMainMenu     action to run when "Main Menu" is clicked
//     */
//    public void show(BorderPane rootLayout,
//                     ArrayList<Player> players,
//                     Runnable onBack,
//                     Runnable onMainMenu) {
//
//        // Apply shared background style
//        MenuUtils.applyBackgroundStyle(rootLayout, );
//
//        // ── Top navigation bar ──────────────────────────────────────────
//        HBox topBar = new HBox();
//        topBar.setPadding(new Insets(20, 20, 0, 20));
//        topBar.setAlignment(Pos.CENTER_LEFT);
//
//        Button backBtn = MenuUtils.createNavButton("←", 60, 30, true);
//        backBtn.setOnAction(e -> onBack.run());
//
//        Region spacer = new Region();
//        HBox.setHgrow(spacer, Priority.ALWAYS);
//
//        Button mainMenuBtn = MenuUtils.createNavButton("Main Menu", 120, 40, false);
//        mainMenuBtn.setOnAction(e -> onMainMenu.run());
//
//        topBar.getChildren().addAll(backBtn, spacer, mainMenuBtn);
//
//        // ── Centre content ───────────────────────────────────────────────
//        VBox centerContent = new VBox(20);
//        centerContent.setAlignment(Pos.TOP_CENTER);
//        centerContent.setPadding(new Insets(0, 0, 10, 0));
//
//        // Row 1 — title
//        VBox titleRow = new VBox(LeaderboardUtils.createTitleLabel());
//        titleRow.setAlignment(Pos.CENTER);
//
//        // Row 2 — search bar
//        Object[] searchResult = LeaderboardUtils.createSearchRow();
//        HBox searchRow  = (HBox)     searchResult[0];
//        TextField searchField = (TextField) searchResult[1];
//
//        // Row 3 — leaderboard box
//        VBox leaderboardBox = LeaderboardUtils.createLeaderboardBox();
//        HBox headerRow      = LeaderboardUtils.createHeaderRow();
//        VBox contentBox     = LeaderboardUtils.createContentBox();
//        ScrollPane scrollPane = LeaderboardUtils.createScrollPane(contentBox);
//
//        // Snapshot of original order for global-rank colouring
//        ArrayList<Player> originalPlayers = new ArrayList<>(players);
//
//        // Initial population
//        LeaderboardUtils.updateLeaderboardContent(contentBox, players, originalPlayers);
//
//        // Live search filter
//        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
//            String query = newVal.toLowerCase();
//            ArrayList<Player> filtered = new ArrayList<>();
//            for (Player p : players) {
//                if (p.name.toLowerCase().contains(query)) {
//                    filtered.add(p);
//                }
//            }
//            LeaderboardUtils.updateLeaderboardContent(contentBox, filtered, originalPlayers);
//        });
//
//        leaderboardBox.getChildren().addAll(headerRow, scrollPane);
//        centerContent.getChildren().addAll(titleRow, searchRow, leaderboardBox);
//
//        // ── Assemble ─────────────────────────────────────────────────────
//        BorderPane leaderboardContent = new BorderPane();
//        leaderboardContent.setTop(topBar);
//        leaderboardContent.setCenter(centerContent);
//
//        rootLayout.setCenter(leaderboardContent);
//    }
//}
