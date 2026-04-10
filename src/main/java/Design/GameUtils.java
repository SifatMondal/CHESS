package Design;

import ChessModel.Board;

import javafx.animation.*;
import javafx.event.Event;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.Priority;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import javafx.stage.Popup;
import javax.swing.*;
import javafx.animation.Interpolator;
import javafx.util.Duration;

/**
 * Utility class for creating all UI components.
 * Game class only calls these methods and handles logic/control flow.
 */
public class GameUtils {

    // ==================== CONSTANTS ====================
    public static final int TILE_SIZE = 72;

    // ==================== CHESS VIEW ====================

    /**
     * Creates a chess board with customizable colors
     * @param board The game board model
     * @param lightSquareColor Color for light squares
     * @param darkSquareColor Color for dark squares
     * @param whitePieceColor Color for white pieces
     * @param blackPieceColor Color for black pieces
     * @param listener Click handler
     * @return Configured ChessView
     */
    public static ChessView createChessView(Board board,
                                            Color lightSquareColor,
                                            Color darkSquareColor,
                                            Color whitePieceColor,
                                            Color blackPieceColor,
                                            ChessView.OnSquareClickedListener listener, boolean isWhite) {
        ChessView chessView = new ChessView(board, lightSquareColor, darkSquareColor,
                whitePieceColor, blackPieceColor, isWhite);
        chessView.setOnSquareClicked(listener);
        return chessView;
    }

    /**
     * Updates chess view theme colors
     */
    public static void updateChessViewTheme(ChessView chessView,
                                            Color lightSquareColor,
                                            Color darkSquareColor,
                                            Color whitePieceColor,
                                            Color blackPieceColor,
                                            boolean isWhite) {
        chessView.updateTheme(lightSquareColor, darkSquareColor, whitePieceColor, blackPieceColor, isWhite);
    }

    // ==================== BUTTON CREATION ====================

    /**
     * Creates a navigation button (back/main menu)
     */

    public static Button createSettingsBtn() {
        Button settingsBtn = new Button("⚙");
        settingsBtn.setPrefSize(30, 30);
        settingsBtn.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #808080 0%, #404040 100%);" +  // grey gradient
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 15px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 5;" +
                        "-fx-border: none;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 2);"
        );

        // Hover effect (slightly lighter grey)
        settingsBtn.setOnMouseEntered(e ->
                settingsBtn.setStyle(
                        "-fx-background-color: linear-gradient(to bottom, #909090 0%, #505050 100%);" +
                                "-fx-text-fill: white;" +
                                "-fx-font-size: 15px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-background-radius: 5;" +
                                "-fx-border: none;" +
                                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 8, 0, 0, 3);" +
                                "-fx-scale-x: 1.05; -fx-scale-y: 1.05;"
                )
        );

        settingsBtn.setOnMouseExited(e ->
                settingsBtn.setStyle(
                        "-fx-background-color: linear-gradient(to bottom, #808080 0%, #404040 100%);" +  // grey gradient
                                "-fx-text-fill: white;" +
                                "-fx-font-size: 15px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-background-radius: 5;" +
                                "-fx-border: none;" +
                                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 2);"
                )
        );

        return settingsBtn;
    }

//    public static Button createSettingsBtn() {
//        Button settingsBtn = new Button("⚙");
//        settingsBtn.setPrefSize(50, 50);
//        settingsBtn.setStyle(
//                "-fx-background-color: linear-gradient(to bottom, #4A4A4A 0%, #2A2A2A 100%);" +
//                        "-fx-text-fill: white;" +
//                        "-fx-font-size: 20px;" +
//                        "-fx-font-weight: bold;" +
//                        "-fx-background-radius: 5;" +
//                        "-fx-border: none;" +
//                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 2);"
//        );
//
//        // Hover effect
//        settingsBtn.setOnMouseEntered(e ->
//                settingsBtn.setStyle(
//                        "-fx-background-color: linear-gradient(to bottom, #5A5A5A 0%, #3A3A3A 100%);" +
//                                "-fx-text-fill: white;" +
//                                "-fx-font-size: 20px;" +
//                                "-fx-font-weight: bold;" +
//                                "-fx-background-radius: 5;" +
//                                "-fx-border: none;" +
//                                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 8, 0, 0, 3);" +
//                                "-fx-scale-x: 1.05; -fx-scale-y: 1.05;"
//                )
//        );
//
//        settingsBtn.setOnMouseExited(e ->
//                settingsBtn.setStyle(
//                        "-fx-background-color: linear-gradient(to bottom, #4A4A4A 0%, #2A2A2A 100%);" +
//                                "-fx-text-fill: white;" +
//                                "-fx-font-size: 20px;" +
//                                "-fx-font-weight: bold;" +
//                                "-fx-background-radius: 5;" +
//                                "-fx-border: none;" +
//                                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 2);"
//                )
//        );
//
//        return settingsBtn;
//    }
//    public static Button createNavButton(String text, double width, double height, boolean isBackButton) {
//        Button button = new Button(text);
//        button.setPrefSize(width, height);
//
//        double fontSize = isBackButton ? height * 0.6 : height * 0.4;
//
//        String baseStyle;
//        String hoverStyle;
//
//        if (isBackButton) {
//            baseStyle = "-fx-background-color: linear-gradient(to bottom, #B51D1D 0%, #E7A0A0 100%);" +
//                    "-fx-text-fill: white;" +
//                    "-fx-font-size: " + fontSize + ";" +
//                    "-fx-font-weight: bold;" +
//                    "-fx-background-radius: 20;" +
//                    "-fx-border: none;" +
//                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 2);";
//
//            hoverStyle = "-fx-background-color: linear-gradient(to bottom, #E7A0A0 0%, #B51D1D 100%);" +
//                    "-fx-text-fill: white;" +
//                    "-fx-font-size: " + fontSize + ";" +
//                    "-fx-font-weight: bold;" +
//                    "-fx-background-radius: 20;" +
//                    "-fx-border: none;" +
//                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 8, 0, 0, 3);";
//        } else {
//            baseStyle = "-fx-background-color: linear-gradient(to bottom, #16A085 0%, #1ABC9C 100%);" +
//                    "-fx-text-fill: white;" +
//                    "-fx-font-size: " + fontSize + ";" +
//                    "-fx-font-weight: bold;" +
//                    "-fx-background-radius: 15;" +
//                    "-fx-border: none;" +
//                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 2);";
//
//            hoverStyle = "-fx-background-color: linear-gradient(to bottom, #1ABC9C 0%, #16A085 100%);" +
//                    "-fx-text-fill: white;" +
//                    "-fx-font-size: " + fontSize + ";" +
//                    "-fx-font-weight: bold;" +
//                    "-fx-background-radius: 15;" +
//                    "-fx-border: none;" +
//                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 8, 0, 0, 3);";
//        }
//
//        button.setStyle(baseStyle);
//        button.setOnMouseEntered(e -> button.setStyle(hoverStyle));
//        button.setOnMouseExited(e -> button.setStyle(baseStyle));
//
//        return button;
//    }

    /**
     * Creates an icon button (for draw/resign)
     */
    public static Button createIconButton(String icon, double width, double height) {
        Button button = new Button(icon);
        button.setPrefSize(width, height);

        String baseStyle = "-fx-background-color: linear-gradient(to bottom, #ffffff 0%, #f0f0f0 100%);" +
                "-fx-text-fill: #2c3e50;" +
                "-fx-font-size: " + (height * 0.5) + ";" +
                "-fx-background-radius: 5;" +
                "-fx-border: none;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 3, 0, 0, 1);";

        String hoverStyle = "-fx-background-color: linear-gradient(to bottom, #f0f0f0 0%, #e0e0e0 100%);" +
                "-fx-text-fill: #1a2632;" +
                "-fx-font-size: " + (height * 0.5) + ";" +
                "-fx-background-radius: 5;" +
                "-fx-border: none;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 2);";

        button.setStyle(baseStyle);
        button.setOnMouseEntered(e -> button.setStyle(hoverStyle));
        button.setOnMouseExited(e -> button.setStyle(baseStyle));

        return button;
    }

    /**
     * Creates the undo button with special style
     */
    public static Button createUndoButton() {
        Button undoBtn = new Button("↩");
        undoBtn.setPrefSize(40, 35);

        String baseStyle = "-fx-background-color: linear-gradient(to bottom, #0dd1e5 0%, #56bcb6 100%);" +
                "-fx-text-fill: black;" +
                "-fx-font-size: 18;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 5;" +
                "-fx-border: none;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 3, 0, 0, 1);";

        String hoverStyle = "-fx-background-color: linear-gradient(to bottom, #0dd1e5 0%, #56bcb6 100%);" +
                "-fx-text-fill: black;" +
                "-fx-font-size: 18;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 5;" +
                "-fx-border: none;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 5, 0, 0, 2);";

        undoBtn.setStyle(baseStyle);
        undoBtn.setOnMouseEntered(e -> undoBtn.setStyle(hoverStyle));
        undoBtn.setOnMouseExited(e -> undoBtn.setStyle(baseStyle));

        return undoBtn;
    }

    /**
     * Creates the exit button
     */
    public static Button createExitButton() {
        Button exitBtn = new Button("Exit");
        exitBtn.setPrefSize(100, 35);

        String baseStyle = "-fx-background-color: linear-gradient(to bottom, #FFFFFF 0%, #ff0000 100%);" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 15;" +
                "-fx-font-weight: bold;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 3, 0, 0, 1);";

        String hoverStyle = "-fx-background-color: linear-gradient(to bottom, #ff0000 0%, #FFFFFF 100%);" +
                "-fx-text-fill: black;" +
                "-fx-font-size: 15;" +
                "-fx-font-weight: bold;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 5, 0, 0, 2);";

        exitBtn.setStyle(baseStyle);
        exitBtn.setOnMouseEntered(e -> exitBtn.setStyle(hoverStyle));
        exitBtn.setOnMouseExited(e -> exitBtn.setStyle(baseStyle));

        return exitBtn;
    }

    /**
     * Creates the pause button
     */
    public static Button createPauseButton() {
        Button pauseBtn = new Button("||");
        pauseBtn.setPrefSize(100, 35);

        String baseStyle = "-fx-background-color: linear-gradient(to bottom, #ffffff 0%, #1f9800 100%);" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 15;" +
                "-fx-font-weight: bold;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 3, 0, 0, 1);";

        String hoverStyle = "-fx-background-color: linear-gradient(to bottom, #1f9800 0%, #f9f9f9 100%);" +
                "-fx-text-fill: black;" +
                "-fx-font-size: 15;" +
                "-fx-font-weight: bold;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 5, 0, 0, 2);";

        pauseBtn.setStyle(baseStyle);
        pauseBtn.setOnMouseEntered(e -> pauseBtn.setStyle(hoverStyle));
        pauseBtn.setOnMouseExited(e -> pauseBtn.setStyle(baseStyle));

        return pauseBtn;
    }

    // ==================== PANEL CREATION ====================

    /**
     * Creates the top panel with move history and controls
     */
    public static VBox createTopPanel(HBox moveHistoryBox, ScrollPane moveScrollPane,
                                      Button undoBtn, Button exitBtn, Button pauseBtn,
                                      Button settingsBtn, Runnable onUndo) {
        VBox topPanel = new VBox(5);
        topPanel.setPadding(new Insets(5, 10, 5, 10));
        topPanel.setPrefHeight(60);

        // Main control bar
        HBox controlBar = new HBox(10);
        controlBar.setAlignment(Pos.CENTER_LEFT);
        controlBar.setPrefHeight(55);

        // Move history area
        if (moveScrollPane != null) {
            controlBar.getChildren().add(moveScrollPane);
        }

        // Undo button
        if (undoBtn != null) {
            undoBtn.setOnAction(e -> onUndo.run());
            controlBar.getChildren().add(undoBtn);
        }

        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        controlBar.getChildren().add(spacer);

        // Control section
        HBox controlSection = new HBox(10);
        controlSection.setAlignment(Pos.CENTER_RIGHT);

        // Right column for Exit and Pause
        VBox rightColumn = new VBox(5);
        rightColumn.setAlignment(Pos.CENTER);
        rightColumn.setPrefWidth(80);

        if (exitBtn != null) rightColumn.getChildren().add(exitBtn);
        if (pauseBtn != null) rightColumn.getChildren().add(pauseBtn);

        controlSection.getChildren().add(rightColumn);
        if (settingsBtn != null) controlSection.getChildren().add(settingsBtn);

        controlBar.getChildren().add(controlSection);
        topPanel.getChildren().add(controlBar);

        return topPanel;
    }

    /**
     * Creates the move history box
     */
    public static HBox createMoveHistoryBox() {
        HBox moveHistoryBox = new HBox(10);
        moveHistoryBox.setAlignment(Pos.CENTER_LEFT);
        moveHistoryBox.setPadding(new Insets(5, 10, 5, 10));
        moveHistoryBox.setPrefWidth(490);
        moveHistoryBox.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #838383 0%, #FFFFFF 100%);" +
                        "-fx-background-radius: 5;" +
                        "-fx-border-color: #aaa;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 5;"
        );

        // Add initial move number
        Text moveNumber = new Text("");
        moveNumber.setStyle("-fx-font-weight: bold; -fx-font-size: 14; -fx-fill: #000000;");
        moveHistoryBox.getChildren().add(moveNumber);

        return moveHistoryBox;
    }

    /**
     * Creates the scroll pane for move history
     */
    public static ScrollPane createMoveScrollPane(HBox moveHistoryBox) {
        ScrollPane moveScrollPane = new ScrollPane(moveHistoryBox);
        moveScrollPane.setFitToHeight(true);
        moveScrollPane.setPrefHeight(40);
        moveScrollPane.setPrefWidth(490);
        moveScrollPane.setMaxWidth(490);
        moveScrollPane.setMinWidth(490);
        moveScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        moveScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        moveScrollPane.setStyle(
                "-fx-background: transparent; -fx-background-color: transparent;" +
                        "-fx-border: none;"
        );
        return moveScrollPane;
    }

    /**
     * Creates a player panel (for both black and white)
     */
    public static HBox createPlayerPanel(String playerColor, boolean isBlack,
                                         String playerName, int rating,
                                         Button offerDrawBtn, Button resignBtn,
                                         Label clockLabel, HBox timeContainer,
                                         Runnable onOfferDraw, Runnable onResign) {
        HBox panel = new HBox(15);
        panel.setPadding(new Insets(5, 15, 5, 15));
        panel.setStyle(
                "-fx-background-color: " + (isBlack ? "#2c3e50" : "#ecf0f1") + ";" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 5, 0, 0, 2);"
        );
        panel.setAlignment(Pos.CENTER_LEFT);
        panel.setPrefHeight(60);
        panel.setMaxHeight(60);

        // Player info section (left side)
        HBox playerInfoLeft = new HBox(10);
        playerInfoLeft.setAlignment(Pos.CENTER_LEFT);
        playerInfoLeft.setPrefWidth(250);

        // King icon
        Label kingIcon = new Label(isBlack ? "♚" : "♔");
        kingIcon.setStyle(
                "-fx-font-size: 32;" +
                        "-fx-text-fill: " + (isBlack ? "white" : "black") + ";" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 3, 0, 0, 1);"
        );

        // Player name
        Label nameLabel = new Label(playerName);
        nameLabel.setStyle(
                "-fx-text-fill: " + (isBlack ? "white" : "black") + ";" +
                        "-fx-font-size: 14;" +
                        "-fx-font-weight: bold;"
        );

        // Player rating
        Label ratingLabel = new Label("(" + rating + ")");
        ratingLabel.setStyle(
                "-fx-text-fill: " + (isBlack ? "#00E5FF" : "#00A020") + ";" +
                        "-fx-font-size: 14;" +
                        "-fx-font-style: italic;"
        );


        playerInfoLeft.getChildren().addAll(kingIcon, nameLabel, ratingLabel);

        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Offer Draw button container
        VBox offerDrawBox = new VBox(2);
        offerDrawBox.setAlignment(Pos.CENTER);

        if (offerDrawBtn != null) {
            offerDrawBtn.setOnAction(e -> onOfferDraw.run());
        }

        Label offerDrawLabel = new Label("Offer Draw");
        offerDrawLabel.setStyle(
                "-fx-text-fill: " + (isBlack ? "white" : "black") + ";" +
                        "-fx-font-size: 9;" +
                        "-fx-font-weight: bold;"
        );

        if (offerDrawBtn != null) {
            offerDrawBox.getChildren().addAll(offerDrawBtn, offerDrawLabel);
        }

        // Resign button container
        VBox resignBox = new VBox(2);
        resignBox.setAlignment(Pos.CENTER);

        if (resignBtn != null) {
            resignBtn.setOnAction(e -> onResign.run());
        }

        Label resignLabel = new Label("Resign");
        resignLabel.setStyle(
                "-fx-text-fill: " + (isBlack ? "white" : "black") + ";" +
                        "-fx-font-size: 9;" +
                        "-fx-font-weight: bold;"
        );

        if (resignBtn != null) {
            resignBox.getChildren().addAll(resignBtn, resignLabel);
        }

        // Small gap
        Region buttonSpacer = new Region();
        buttonSpacer.setPrefWidth(10);

        // Clock box
        HBox clockBox = new HBox(10);
        clockBox.setAlignment(Pos.CENTER_RIGHT);
        clockBox.setPrefWidth(120);
        clockBox.setMinWidth(120);

        if (timeContainer != null) {
            clockBox.getChildren().add(timeContainer);
        }

        // Build panel
        panel.getChildren().addAll(
                playerInfoLeft,
                spacer,
                offerDrawBox,
                resignBox,
                buttonSpacer,
                clockBox
        );

        return panel;
    }

    /**
     * Creates a time container with clock icon and label
     */
    public static HBox createTimeContainer(boolean isBlack, Label timeLabel) {
        HBox timeContainer = new HBox(5);
        timeContainer.setAlignment(Pos.CENTER);
        timeContainer.setPadding(new Insets(3, 8, 3, 8));
        timeContainer.setStyle(
                "-fx-background-color: " + (isBlack ? "#34495e" : "#ecf0f1") + ";" +
                        "-fx-background-radius: 5;" +
                        "-fx-border-color: " + (isBlack ? "#7f8c8d" : "#bdc3c7") + ";" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 5;"
        );

        Label clockIcon = new Label("⏱");
        clockIcon.setStyle(
                "-fx-font-size: 18;" +
                        "-fx-text-fill: " + (isBlack ? "#ecf0f1" : "#2c3e50") + ";"
        );

        if (timeLabel != null) {
            timeContainer.getChildren().addAll(clockIcon, timeLabel);
        }

        return timeContainer;
    }

    /**
     * Creates a time label
     */
    public static Label createTimeLabel(String time, boolean isBlack) {
        Label timeLabel = new Label(time);
        timeLabel.setStyle(
                "-fx-font-size: 16;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-family: 'Monospaced';" +
                        "-fx-text-fill: " + (isBlack ? "#95a5a6" : "#7f8c8d") + ";"
        );
        return timeLabel;
    }

    // ==================== POPUP CREATION ====================

    /**
     * Creates a draw offer popup
     */
    public static Popup createDrawOfferPopup(boolean forBlackPlayer,
                                             Runnable onAccept, Runnable onReject) {
        Popup drawPopup = new Popup();
        drawPopup.setAutoHide(false);
        drawPopup.setHideOnEscape(false);

        HBox popupContent = new HBox(15);
        popupContent.setAlignment(Pos.CENTER_LEFT);
        popupContent.setPrefHeight(50);
        popupContent.setMaxHeight(50);
        popupContent.setMinHeight(50);
        popupContent.setPadding(new Insets(0, 8, 0, 10));
        popupContent.setStyle(
                "-fx-background-color: " + (forBlackPlayer ? "#34495e" : "#ffffff") + ";" +
                        "-fx-border-color: " + (forBlackPlayer ? "#7f8c8d" : "#bdc3c7") + ";" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 3, 0, 0, 2);"
        );

        Label questionLabel = new Label("Accept Draw?");
        questionLabel.setStyle(
                "-fx-text-fill: " + (forBlackPlayer ? "white" : "black") + ";" +
                        "-fx-font-size: 13;" +
                        "-fx-font-weight: bold;"
        );

        Button yesBtn = new Button("✓");
        yesBtn.setPrefSize(35, 30);
        yesBtn.setStyle(
                "-fx-background-color: #27ae60;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 18;" +
                        "-fx-background-radius: 5;" +
                        "-fx-cursor: hand;" +
                        "-fx-padding: 0;"
        );
        yesBtn.setOnAction(e -> {
            if (onAccept != null) onAccept.run();
            drawPopup.hide();  // This works because drawPopup is effectively final
        });

        Button noBtn = new Button("✗");
        noBtn.setPrefSize(35, 30);
        noBtn.setStyle(
                "-fx-background-color: #c0392b;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 18;" +
                        "-fx-background-radius: 5;" +
                        "-fx-cursor: hand;" +
                        "-fx-padding: 0;"
        );
        noBtn.setOnAction(e -> {
            if (onReject != null) onReject.run();
            drawPopup.hide();
        });

        // Hover effects
        yesBtn.setOnMouseEntered(e -> yesBtn.setStyle(
                "-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold; " +
                        "-fx-font-size: 18; -fx-background-radius: 5; -fx-cursor: hand; -fx-padding: 0;"
        ));
        yesBtn.setOnMouseExited(e -> yesBtn.setStyle(
                "-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; " +
                        "-fx-font-size: 18; -fx-background-radius: 5; -fx-cursor: hand; -fx-padding: 0;"
        ));

        noBtn.setOnMouseEntered(e -> noBtn.setStyle(
                "-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; " +
                        "-fx-font-size: 18; -fx-background-radius: 5; -fx-cursor: hand; -fx-padding: 0;"
        ));
        noBtn.setOnMouseExited(e -> noBtn.setStyle(
                "-fx-background-color: #c0392b; -fx-text-fill: white; -fx-font-weight: bold; " +
                        "-fx-font-size: 18; -fx-background-radius: 5; -fx-cursor: hand; -fx-padding: 0;"
        ));

        popupContent.getChildren().addAll(questionLabel, yesBtn, noBtn);
        drawPopup.getContent().add(popupContent);

        return drawPopup;
    }

    /**
     * Creates a 50-move rule draw popup
     */
    public static Popup createFiftyMovePopup(boolean forBlackPlayer, Runnable onClaim) {
        Popup drawPopup = new Popup();
        drawPopup.setAutoHide(false);
        drawPopup.setHideOnEscape(false);

        HBox popupContent = new HBox(15);
        popupContent.setAlignment(Pos.CENTER_LEFT);
        popupContent.setPrefHeight(50);
        popupContent.setMaxHeight(50);
        popupContent.setMinHeight(50);
        popupContent.setPadding(new Insets(0, 8, 0, 10));
        popupContent.setStyle(
                "-fx-background-color: " + (forBlackPlayer ? "#34495e" : "#ffffff") + ";" +
                        "-fx-border-color: " + (forBlackPlayer ? "#7f8c8d" : "#bdc3c7") + ";" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 3, 0, 0, 2);"
        );

        Label questionLabel = new Label("Claim draw?");
        questionLabel.setStyle(
                "-fx-text-fill: " + (forBlackPlayer ? "white" : "black") + ";" +
                        "-fx-font-size: 13;" +
                        "-fx-font-weight: bold;"
        );

        Button yesBtn = new Button("✓");
        yesBtn.setPrefSize(35, 30);
        yesBtn.setStyle(
                "-fx-background-color: #27ae60;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 18;" +
                        "-fx-background-radius: 5;" +
                        "-fx-cursor: hand;" +
                        "-fx-padding: 0;"
        );
        yesBtn.setOnAction(e -> {
            if (onClaim != null) onClaim.run();
            drawPopup.hide();
        });

        // Hover effect
        yesBtn.setOnMouseEntered(e -> yesBtn.setStyle(
                "-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold; " +
                        "-fx-font-size: 18; -fx-background-radius: 5; -fx-cursor: hand; -fx-padding: 0;"
        ));
        yesBtn.setOnMouseExited(e -> yesBtn.setStyle(
                "-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; " +
                        "-fx-font-size: 18; -fx-background-radius: 5; -fx-cursor: hand; -fx-padding: 0;"
        ));

        popupContent.getChildren().addAll(questionLabel, yesBtn);
        drawPopup.getContent().add(popupContent);

        return drawPopup;
    }

    /**
     * Creates a pawn promotion popup
     */
    public static Stage createPawnPromotionPopup(Window owner, int currentSide,
                                                 PromotionCallback callback) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.initOwner(owner);
        popup.initStyle(StageStyle.TRANSPARENT);
        popup.setResizable(false);

        String[] symbols = {"♕", "♖", "♘", "♗"}; // Queen, Rook, Knight, Bishop

        HBox piecesBox = new HBox(20);
        piecesBox.setAlignment(Pos.CENTER);

        for (int i = 0; i < 4; i++) {
            Text pieceText = new Text(symbols[i]);

            if (currentSide == 1) { // White
                pieceText.setFont(Font.font("Arial", FontWeight.NORMAL, 48));
                pieceText.setFill(Color.WHITE);
                pieceText.setStroke(Color.BLACK);
                pieceText.setStrokeWidth(1);
            } else { // Black
                pieceText.setFont(Font.font("Arial", FontWeight.NORMAL, 48));
                pieceText.setFill(Color.BLACK);
                pieceText.setStroke(Color.BLACK);
                pieceText.setStrokeWidth(2);
            }

            pieceText.setStyle("-fx-cursor: hand;");

            StackPane pieceContainer = new StackPane(pieceText);
            pieceContainer.setPadding(new Insets(10));
            pieceContainer.setStyle(
                    "-fx-background-color: rgba(255,255,255,0.1);" +
                            "-fx-background-radius: 10;" +
                            "-fx-cursor: hand;"
            );

            // Hover effect
            pieceContainer.setOnMouseEntered(e -> pieceContainer.setStyle(
                    "-fx-background-color: rgba(255,215,0,0.3);" +
                            "-fx-background-radius: 10;" +
                            "-fx-cursor: hand;"
            ));
            pieceContainer.setOnMouseExited(e -> pieceContainer.setStyle(
                    "-fx-background-color: rgba(255,255,255,0.1);" +
                            "-fx-background-radius: 10;" +
                            "-fx-cursor: hand;"
            ));

            final int choice = i + 1;
            pieceContainer.setOnMouseClicked(e -> {
                if (callback != null) callback.onPromotion(choice);
                popup.close();
            });

            piecesBox.getChildren().add(pieceContainer);
        }

        VBox content = new VBox(30, piecesBox);
        content.setAlignment(Pos.CENTER);
        content.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #DEB887, #8B4513);" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-radius: 20;" +
                        "-fx-border-color: gold;" +
                        "-fx-border-width: 2;" +
                        "-fx-padding:30;"
        );

        StackPane root = new StackPane(content);
        root.setStyle("-fx-background-color: transparent;");

        // Close when clicking outside
        root.setOnMouseClicked(e -> popup.close());
        content.setOnMouseClicked(Event::consume);

        Scene scene = new Scene(root, 400, 200);
        scene.setFill(Color.TRANSPARENT);
        popup.setScene(scene);

        return popup;
    }

    /**
     * Creates a game result popup
     */
    public static Stage createResultPopup(Window owner, String message,
                                          Runnable onOk, Runnable onExit) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.initOwner(owner);
        popup.initStyle(StageStyle.TRANSPARENT);
        popup.setResizable(false);

        Label title = new Label(message);
        title.setStyle(
                "-fx-font-size: 22px;" +
                        "-fx-font-family: 'Georgia';" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #FFFFFF;" +
                        "-fx-effect: dropshadow(gaussian, #2C3E50, 5, 0, 0, 2);"
        );

        Button okButton = MenuUtils.createMenuButton("OK", 100, 40);
        Button exitButton = MenuUtils.createMenuButton("Menu", 100, 40);

        okButton.setOnAction(e -> {
            if (onOk != null) onOk.run();
            popup.close();
        });

        exitButton.setOnAction(e -> {
            if (onExit != null) onExit.run();
            popup.close();
        });

        HBox buttonBox = new HBox(20, okButton, exitButton);
        buttonBox.setAlignment(Pos.CENTER);

        VBox content = new VBox(30, title, buttonBox);
        content.setAlignment(Pos.CENTER);
        content.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #4A6FA5 0%, #2C3E50 100%);" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-color: #7F8C8D;" +
                        "-fx-border-width: 3;" +
                        "-fx-padding: 20;"
        );

        StackPane root = new StackPane(content);
        root.setStyle("-fx-background-color: transparent;");

        Scene scene = new Scene(root, 450, 180);
        scene.setFill(Color.TRANSPARENT);
        popup.setScene(scene);

        return popup;
    }

    // ==================== UTILITY METHODS ====================

    /**
     * Adds window listeners to make popup follow window
     */

    public static void addPopupWindowListeners(Popup popup, Window window, double relX, double relY) {
        window.xProperty().addListener((obs, oldVal, newVal) -> {
            if (popup.isShowing()) {
                popup.setX(newVal.doubleValue() + relX);
            }
        });

        window.yProperty().addListener((obs, oldVal, newVal) -> {
            if (popup.isShowing()) {
                popup.setY(newVal.doubleValue() + relY);
            }
        });

        if (window instanceof Stage stage) {
            stage.iconifiedProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal && popup.isShowing()) {
                    popup.hide();
                    popup.setUserData(true);
                } else if (!newVal && popup.getUserData() != null && (boolean)popup.getUserData()) {
                    popup.show(window, window.getX() + relX, window.getY() + relY);
                    popup.setUserData(null);
                }
            });
        }
    }

    /**
     * Formats time string
     */
    public static String formatTime(double sec) {
        int totalSeconds = (int) sec;
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;

        if (minutes == 0) {
            return "0:" + String.format("%02d", seconds);
        } else {
            return minutes + ":" + String.format("%02d", seconds);
        }
    }

    /**
     * Callback interface for pawn promotion
     */
    public interface PromotionCallback {
        void onPromotion(int choice);
    }



    // Extras for vs COMPUTER
    /**
     * Creates a top panel WITHOUT pause button
     * For vs Computer mode - exit button in middle row
     */

    public static VBox createTopPanel(ScrollPane moveScrollPane,
                                      Button undoBtn, Button exitBtn,
                                      Button settingsBtn, Runnable onUndo) {
        VBox topPanel = new VBox(5);
        topPanel.setPadding(new Insets(5, 10, 5, 10));
        topPanel.setPrefHeight(80);
        topPanel.setMinHeight(80);
        topPanel.setMaxHeight(80);

        // Main control bar
        HBox controlBar = new HBox(10);
        controlBar.setAlignment(Pos.CENTER_LEFT);
        controlBar.setPrefHeight(70);
        controlBar.setMinHeight(70);
        controlBar.setMaxHeight(70);

        // Move history area
        if (moveScrollPane != null) {
            moveScrollPane.setPrefHeight(60);
            controlBar.getChildren().add(moveScrollPane);
        }

        // Undo button
        if (undoBtn != null) {
            undoBtn.setPrefSize(40, 40);
            undoBtn.setOnAction(e -> onUndo.run());
            controlBar.getChildren().add(undoBtn);
        }

        // Spacer to push content right
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        controlBar.getChildren().add(spacer);

        // Control section
        HBox controlSection = new HBox(10);
        controlSection.setAlignment(Pos.CENTER_RIGHT);
        controlSection.setPrefHeight(70);
        controlSection.setMinHeight(70);
        controlSection.setMaxHeight(70);

        // For settings button - it's in HBox so naturally centered vertically
        if (settingsBtn != null) {
            settingsBtn.setPrefSize(40, 40);
        }

        // For exit button - need to center it vertically in the space
        if (exitBtn != null) {
            exitBtn.setPrefSize(70, 30);

            // Create a VBox with top and bottom spacers to center the exit button
            VBox exitContainer = new VBox();
            exitContainer.setAlignment(Pos.CENTER);
            exitContainer.setPrefHeight(70);
            exitContainer.setMinHeight(70);
            exitContainer.setMaxHeight(70);
            exitContainer.setPrefWidth(80);

            // Top spacer (pushes button down)
            Region topSpacer = new Region();
            VBox.setVgrow(topSpacer, Priority.ALWAYS);

            // Bottom spacer (equal to top spacer for perfect centering)
            Region bottomSpacer = new Region();
            VBox.setVgrow(bottomSpacer, Priority.ALWAYS);

            exitContainer.getChildren().addAll(topSpacer, exitBtn, bottomSpacer);
            controlSection.getChildren().add(exitContainer);
        }

        if (settingsBtn != null) {
            controlSection.getChildren().add(settingsBtn);
        }

        controlBar.getChildren().add(controlSection);
        topPanel.getChildren().add(controlBar);

        return topPanel;
    }


    /**
     * Player panel with resign button only (for human vs computer)
     */
    public static HBox createPlayerPanel(boolean isBlack,
                                         String playerName,
                                         Button resignBtn,
                                         Runnable onResign) {

        // Create panel with basic structure
        HBox panel = new HBox(15);
        panel.setPadding(new Insets(5, 15, 5, 15));
        panel.setStyle(
                "-fx-background-color: " + (isBlack ? "#2c3e50" : "#ecf0f1") + ";" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 5, 0, 0, 2);"
        );
        panel.setAlignment(Pos.CENTER_LEFT);
        panel.setPrefHeight(60);
        panel.setMaxHeight(60);

        // Player info section
        HBox playerInfoLeft = new HBox(10);
        playerInfoLeft.setAlignment(Pos.CENTER_LEFT);
        playerInfoLeft.setPrefWidth(150);

        // King icon
        Label kingIcon = new Label(isBlack ? "♚" : "♔");
        kingIcon.setStyle(
                "-fx-font-size: 32;" +
                        "-fx-text-fill: " + (isBlack ? "white" : "black") + ";" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 3, 0, 0, 1);"
        );

        // Player name
        Label nameLabel = new Label(playerName);
        nameLabel.setStyle(
                "-fx-text-fill: " + (isBlack ? "white" : "black") + ";" +
                        "-fx-font-size: 14;" +
                        "-fx-font-weight: bold;"
        );

        playerInfoLeft.getChildren().addAll(kingIcon, nameLabel);

        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Resign button container
        VBox resignBox = new VBox(2);
        resignBox.setAlignment(Pos.CENTER);

        if (resignBtn != null) {
            resignBtn.setOnAction(e -> {
                if (onResign != null) onResign.run();
            });

            Label resignLabel = new Label("Resign");
            resignLabel.setStyle(
                    "-fx-text-fill: " + (isBlack ? "white" : "black") + ";" +
                            "-fx-font-size: 9;" +
                            "-fx-font-weight: bold;"
            );
            resignBox.getChildren().addAll(resignBtn, resignLabel);
        }

        // Empty spacer where clock would be
        Region emptySpace = new Region();
        emptySpace.setPrefWidth(120);

        // Build panel
        panel.getChildren().addAll(
                playerInfoLeft,
                spacer,
                resignBox,
                emptySpace
        );

        return panel;
    }

    /**
     * Minimal player panel with NO buttons (for computer player)
     */
    public static HBox createComputerPanel(boolean isBlack,
                                         String playerName) {

        // Create panel with basic structure
        HBox panel = new HBox(15);
        panel.setPadding(new Insets(5, 15, 5, 15));
        panel.setStyle(
                "-fx-background-color: " + (isBlack ? "#2c3e50" : "#ecf0f1") + ";" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 5, 0, 0, 2);"
        );
        panel.setAlignment(Pos.CENTER_LEFT);
        panel.setPrefHeight(60);
        panel.setMaxHeight(60);

        // Player info section
        HBox playerInfoLeft = new HBox(10);
        playerInfoLeft.setAlignment(Pos.CENTER_LEFT);
        playerInfoLeft.setPrefWidth(150);

        // King icon
        Label kingIcon = new Label(isBlack ? "♚" : "♔");
        kingIcon.setStyle(
                "-fx-font-size: 32;" +
                        "-fx-text-fill: " + (isBlack ? "white" : "black") + ";" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 3, 0, 0, 1);"
        );

        // Player name
        Label nameLabel = new Label(playerName);
        nameLabel.setStyle(
                "-fx-text-fill: " + (isBlack ? "white" : "black") + ";" +
                        "-fx-font-size: 14;" +
                        "-fx-font-weight: bold;"
        );

        playerInfoLeft.getChildren().addAll(kingIcon, nameLabel);

        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Empty spaces where buttons and clock would be
        Region emptySpace1 = new Region();
        emptySpace1.setPrefWidth(70); // Space where resign button would be

        Region emptySpace2 = new Region();
        emptySpace2.setPrefWidth(120); // Space where clock would be

        // Build panel
        panel.getChildren().addAll(
                playerInfoLeft,
                spacer,
                emptySpace1,
                emptySpace2
        );

        return panel;
    }
}
