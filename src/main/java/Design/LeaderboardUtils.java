package Design;

import PlayerStats.Player;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;

import java.util.ArrayList;

/**
 * LeaderboardUtils — Design package
 *
 * Contains all static, reusable UI-building methods for the Leaderboard page.
 * None of these methods hold state; they purely construct and return JavaFX nodes.
 * Call them from LeaderboardController (or anywhere else) whenever you need
 * leaderboard-style UI pieces.
 */
public class LeaderboardUtils {

    // -------------------------------------------------------------------------
    // Title
    // -------------------------------------------------------------------------

    public static Label createTitleLabel() {
        Label titleLabel = new Label("LEADERBOARD");
        titleLabel.setStyle(
                "-fx-font-size: 38px; -fx-font-weight: bold; -fx-font-family: 'Times New Roman';" +
                        "-fx-text-fill: gold; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 10, 0, 0, 5);"
        );
//        titleLabel.setStyle(
//                "-fx-font-size: 42px;" +hh
//                        "-fx-font-weight: bold;" +
//                        "-fx-font-family: 'Times New Roman';" +
//                        "-fx-text-fill: gold;" +
//                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 2, 0, 0, 5);"
//        );
        return titleLabel;
    }

    // -------------------------------------------------------------------------
    // Search row  (quote label + spacer + search box)
    // -------------------------------------------------------------------------

    /**
     * Builds the full search row.
     * The caller must attach a listener to the returned TextField to filter results.
     *
     * @return  HBox[0] = the row,  HBox[1] is embedded — use getSearchField() instead.
     *          Actually returns an Object[]{HBox row, TextField searchField}.
     */
//    public static Object[] createSearchRow() {
//        HBox searchRow = new HBox();
//        searchRow.setAlignment(Pos.CENTER_RIGHT);
//        searchRow.setPadding(new Insets(30, 40, 5, 0));
//
//        HBox searchBox = new HBox(10);
//        searchBox.setAlignment(Pos.CENTER_RIGHT);
//        searchBox.setMaxWidth(300);
//        searchBox.setStyle(
//                "-fx-background-color: linear-gradient(to bottom, #8B4513 0%, #654321 100%);" +
//                        "-fx-background-radius: 25;" +
//                        "-fx-border-radius: 25;" +
//                        "-fx-border-color: #FFD700;" +
//                        "-fx-border-width: 2;" +
//                        "-fx-padding: 8 20 8 20;" +
//                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 5, 0, 0, 2);"
//        );
//
//        Label searchIcon = new Label("🔍");
//        searchIcon.setStyle("-fx-font-size: 18px; -fx-text-fill: #FFD700;");
//
//        TextField searchField = new TextField();
//        searchField.setPromptText("Search player...");
//        searchField.setStyle(
//                "-fx-background-color: transparent;" +
//                        "-fx-text-fill: #FFD700;" +
//                        "-fx-prompt-text-fill: #DAA520;" +
//                        "-fx-font-size: 14px;" +
//                        "-fx-font-weight: bold;" +
//                        "-fx-border: none;"
//        );
//        searchField.setPrefWidth(200);
//
//        Label quoteLabel = new Label("\"Not winning is just not an option\"\n                                  - Magnus Carlsen");
//        quoteLabel.setStyle(
//                "-fx-font-size: 14px;" +
//                        "-fx-font-style: italic;" +
//                        "-fx-text-fill: #ffffff;" +
//                        "-fx-padding: 0 0 0 60;"
//        );
//
//        Region flexSpacer = new Region();
//        HBox.setHgrow(flexSpacer, Priority.ALWAYS);
//
//        searchBox.getChildren().addAll(searchIcon, searchField);
//        searchRow.getChildren().addAll(quoteLabel, flexSpacer, searchBox);
//
//        return new Object[]{searchRow, searchField};
//    }

    public static Object[] createSearchRow() {
        HBox searchRow = new HBox();
        searchRow.setAlignment(Pos.CENTER_RIGHT);
        searchRow.setPadding(new Insets(30, 40, 5, 0));

        HBox searchBox = new HBox(10);
        searchBox.setAlignment(Pos.CENTER_RIGHT);
        searchBox.setMaxWidth(300);
        searchBox.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #1a5a8a 0%, #0a2a4a 100%);" +
                        "-fx-background-radius: 25;" +
                        "-fx-border-radius: 25;" +
                        "-fx-border-color: #87CEEB;" +
                        "-fx-border-width: 2;" +
                        "-fx-padding: 8 20 8 20;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 8, 0, 0, 3);"
        );

        Label searchIcon = new Label("🔍");
        searchIcon.setStyle("-fx-font-size: 18px; -fx-text-fill: #E8F4FD;");

        TextField searchField = new TextField();
        searchField.setPromptText("Search player...");
        searchField.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #E8F4FD;" +
                        "-fx-prompt-text-fill: #87CEEB;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-border: none;"
        );
        searchField.setPrefWidth(200);

        Label quoteLabel = new Label("\"Not winning is just not an option\"\n                                  - Magnus Carlsen");
        quoteLabel.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-font-style: italic;" +
                        "-fx-text-fill: rgba(255,255,255,0.85);" +
                        "-fx-padding: 0 0 0 60;"
        );

        Region flexSpacer = new Region();
        HBox.setHgrow(flexSpacer, Priority.ALWAYS);

        searchBox.getChildren().addAll(searchIcon, searchField);
        searchRow.getChildren().addAll(quoteLabel, flexSpacer, searchBox);

        return new Object[]{searchRow, searchField};
    }

    // -------------------------------------------------------------------------
    // Leaderboard box  (outer container + header row)
    // -------------------------------------------------------------------------

    public static VBox createLeaderboardBox() {
        VBox box = new VBox(15);
        box.setMaxWidth(620);
        box.setStyle(
                "-fx-background-color: linear-gradient(to right, #C0C0C0 0%, #E8E8E8 50%, #FFFFFF 100%);" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-radius: 20;" +
                        "-fx-border-color: linear-gradient(to right, #FFD700, #B8860B);" +
                        "-fx-border-width: 3;" +
                        "-fx-padding: 25 25 10 25;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 20, 0, 0, 10);"
        );
        return box;
    }

    public static HBox createHeaderRow() {
        HBox headerRow = new HBox(8);
        headerRow.setAlignment(Pos.CENTER);
        headerRow.setPadding(new Insets(0, 0, 15, 0));
        headerRow.setStyle("-fx-border-color: transparent transparent #B8860B transparent; -fx-border-width: 0 0 3 0;");

        String headerStyle = "-fx-font-size: 16px; -fx-font-weight: bold; -fx-font-family: 'Times New Roman'; -fx-text-fill: #4A0404;";

        Label slHeader = new Label("SL");
        slHeader.setStyle(headerStyle);
        slHeader.setPrefWidth(40);
        slHeader.setAlignment(Pos.CENTER);

        HBox nameHeaderBox = new HBox(2);
        nameHeaderBox.setAlignment(Pos.CENTER_LEFT);
        nameHeaderBox.setPrefWidth(295);

        Label nameHeaderLabel = new Label("NAME");
        nameHeaderLabel.setStyle(headerStyle);

        Label ratingHeaderLabel = new Label("(RATING)");
        ratingHeaderLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-font-family: 'Times New Roman'; -fx-text-fill: #2E8B57;");

        nameHeaderBox.getChildren().addAll(nameHeaderLabel, ratingHeaderLabel);

        Label winHeader = new Label("WIN");
        winHeader.setStyle(headerStyle);
        winHeader.setPrefWidth(80);
        winHeader.setAlignment(Pos.CENTER);

        Label drawHeader = new Label("DRAW");
        drawHeader.setStyle(headerStyle);
        drawHeader.setPrefWidth(80);
        drawHeader.setAlignment(Pos.CENTER);

        Label lossHeader = new Label("LOSS");
        lossHeader.setStyle(headerStyle);
        lossHeader.setPrefWidth(85);
        lossHeader.setAlignment(Pos.CENTER);

        headerRow.getChildren().addAll(slHeader, nameHeaderBox, winHeader, drawHeader, lossHeader);
        return headerRow;
    }

    // -------------------------------------------------------------------------
    // Content box + scroll pane
    // -------------------------------------------------------------------------

    public static VBox createContentBox() {
        VBox contentBox = new VBox(8);
        contentBox.setAlignment(Pos.TOP_CENTER);
        contentBox.setPrefWidth(550);
        return contentBox;
    }

    public static ScrollPane createScrollPane(VBox contentBox) {
        ScrollPane scrollPane = new ScrollPane(contentBox);
        scrollPane.setPrefHeight(450);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle(
                "-fx-background: transparent;" +
                        "-fx-background-color: transparent;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;"
        );
        contentBox.prefWidthProperty().bind(scrollPane.widthProperty().subtract(20));
        return scrollPane;
    }

    // -------------------------------------------------------------------------
    // Content population  (call every time the list changes / filter changes)
    // -------------------------------------------------------------------------

    /**
     * Clears {@code contentBox} and repopulates it from {@code playerList}.
     *
     * @param contentBox      the VBox inside the scroll pane
     * @param playerList      the (possibly filtered) list to display
     * @param originalPlayers the full unfiltered list — used to determine global rank / medal colours
     */
    public static void updateLeaderboardContent(VBox contentBox,
                                                ArrayList<Player> playerList,
                                                ArrayList<Player> originalPlayers) {
        contentBox.getChildren().clear();

        if (playerList.isEmpty()) {
            Label noResults = new Label("No players to show");
            noResults.setStyle(
                    "-fx-font-size: 24px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-font-family: 'Times New Roman';" +
                            "-fx-text-fill: #8B4513;" +
                            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 1);"
            );
            VBox emptyBox = new VBox(noResults);
            emptyBox.setAlignment(Pos.CENTER);
            emptyBox.setPrefHeight(400);
            contentBox.getChildren().add(emptyBox);
        } else {
            for (int i = 0; i < playerList.size(); i++) {
                Player p = playerList.get(i);
                int globalRank = originalPlayers.indexOf(p) + 1;
                HBox row = createLeaderboardRow(i + 1, p, globalRank, playerList.size());
                contentBox.getChildren().add(row);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Individual row
    // -------------------------------------------------------------------------

    /**
     * Builds a single decorated leaderboard row (with optional separator line).
     *
     * @param displayRank   position within the currently shown list (1-based)
     * @param player        the player to display
     * @param globalRank    position in the original unfiltered list (determines medal colour)
     * @param totalShown    total rows being shown (used to decide whether to draw the separator)
     */
    public static HBox createLeaderboardRow(int displayRank, Player player,
                                            int globalRank, int totalShown) {
        VBox container = new VBox();
        container.setAlignment(Pos.CENTER);

        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER);
        row.setPadding(new Insets(8, 0, 8, 0));

        // Medal / name colour
        String nameColor;
        String glowEffect = "";
        if (globalRank == 1) {
            nameColor = "#FFD700";
            glowEffect = "-fx-effect: dropshadow(gaussian, rgba(255,215,0,0.5), 10, 0, 0, 0);";
        } else if (globalRank == 2) {
            nameColor = "#C0C0C0";
            glowEffect = "-fx-effect: dropshadow(gaussian, rgba(192,192,192,0.5), 8, 0, 0, 0);";
        } else if (globalRank == 3) {
            nameColor = "#CD7F32";
            glowEffect = "-fx-effect: dropshadow(gaussian, rgba(205,127,50,0.5), 8, 0, 0, 0);";
        } else {
            nameColor = "#2C3E50";
        }

        Label rankLabel = new Label(String.valueOf(displayRank));
        rankLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-font-family: 'Arial'; -fx-text-fill: #2C3E50;");
        rankLabel.setPrefWidth(30);
        rankLabel.setAlignment(Pos.CENTER);

        Label nameOnlyLabel = new Label(player.getUserName());
        nameOnlyLabel.setStyle(
                "-fx-font-size: " + (globalRank <= 3 ? "18px" : "16px") + ";" +
                        "-fx-font-weight: 900;" +
                        "-fx-font-family: 'Arial Black';" +
                        "-fx-text-fill: " + nameColor + ";" +
                        glowEffect
        );

        Label ratingLabel = new Label("(" + player.getRating() + ")");
        ratingLabel.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: normal;" +
                        "-fx-font-family: 'Arial';" +
                        "-fx-text-fill: #2E8B57;" +
                        "-fx-font-style: italic;"
        );

        HBox nameWithRating = new HBox(2);
        nameWithRating.setAlignment(Pos.CENTER_LEFT);
        nameWithRating.setPrefWidth(300);
        nameWithRating.getChildren().addAll(nameOnlyLabel, ratingLabel);

        Label winLabel  = buildStatLabel(String.valueOf(player.getWin()),  70);
        Label drawLabel = buildStatLabel(String.valueOf(player.getDraw()), 70);
        Label lossLabel = buildStatLabel(String.valueOf(player.getLoss()), 70);

        row.getChildren().addAll(rankLabel, nameWithRating, winLabel, drawLabel, lossLabel);
        container.getChildren().add(row);

        // Separator line (skip after the last row)
        if (displayRank < totalShown) {
            StackPane lineContainer = new StackPane();
            lineContainer.setPadding(new Insets(2, 0, 2, 0));
            lineContainer.setPrefWidth(580);

            Rectangle line = new Rectangle(500, 2);
            line.setStrokeLineCap(StrokeLineCap.ROUND);

            Stop[] stops = {
                    new Stop(0,   Color.TRANSPARENT),
                    new Stop(0.1, Color.rgb(192, 192, 192, 0.3)),
                    new Stop(0.5, Color.rgb(105, 105, 105, 0.8)),
                    new Stop(0.9, Color.rgb(192, 192, 192, 0.3)),
                    new Stop(1,   Color.TRANSPARENT)
            };
            line.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE, stops));

            lineContainer.getChildren().add(line);
            container.getChildren().add(lineContainer);
        }

        HBox wrapper = new HBox(container);
        wrapper.setAlignment(Pos.CENTER);
        return wrapper;
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private static Label buildStatLabel(String text, double prefWidth) {
        Label label = new Label(text);
        label.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-font-family: 'Arial'; -fx-text-fill: #2C3E50;");
        label.setPrefWidth(prefWidth);
        label.setAlignment(Pos.CENTER);
        return label;
    }
}

