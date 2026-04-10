package Design;

import ControlFlow.PreLoad;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Popup;
import javafx.stage.Window;

import java.awt.*;

import static Design.GameUtils.addPopupWindowListeners;

/**
 * MenuUtils — Design package
 *
 * Pure static UI factory methods for all menu screens.
 * Zero knowledge of MainFX — never imports it, never references it.
 * Just like GameUtils: creates styled components and returns them.
 * MainFX calls these methods then wires all actions itself.
 */
public class MenuUtils {

    // ==================== BACKGROUND ====================

    public static void applyBackgroundStyle(BorderPane root) {
        root.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #FFFFFF 0%, #30EEFF 35%);" +
                        "-fx-background-image: url('" + PreLoad.MENU_BG_IMG.getUrl() + "');" +
                        "-fx-background-size: cover;" +
                        "-fx-background-position: center;"
        );
    }

    // ==================== BUTTONS ====================

    /**
     * Large white→black gradient menu button.
     */
    public static Button createMenuButton(String text, double width, double height) {
        Button button = new Button(text);
        button.setPrefSize(width, height);

        String base  = "-fx-background-color: linear-gradient(to bottom, #99B1FF 0%, #102159 100%);" +
                "-fx-text-fill: white; -fx-font-size: 16; -fx-font-weight: bold;" +
                "-fx-background-radius: 0; -fx-border: none;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.35), 10, 0, 0, 5);";
        String hover = "-fx-background-color: linear-gradient(to bottom, #F2DE00 0%, #E8E861 100%);" +
                "-fx-text-fill: black; -fx-font-size: 16; -fx-font-weight: bold;" +
                "-fx-background-radius: 0; -fx-border: none;" +
                "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0,0.75), 15, 0, 0, 7);";

        button.setStyle(base);
        button.setOnMouseEntered(e -> button.setStyle(hover));
        button.setOnMouseExited(e  -> button.setStyle(base));
        return button;
    }

    /**
     * Small navigation button — red back arrow or teal main-menu style.
     */
    public static Button createNavButton(String text, double width, double height,
                                         boolean isBackButton) {
        Button button = new Button(text);
        button.setPrefSize(width, height);

        double backFontSize = height * 0.6;
        double menuFontSize = height * 0.4;

        String backBase  = "-fx-background-color: rgba(255,255,255,0.75);" +
                "-fx-text-fill: black; -fx-font-size: " + backFontSize + "; -fx-font-weight: bold;" +
                "-fx-background-radius: 20; -fx-border: none;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 2);";
        String backHover = "-fx-background-color: rgba(255,255,255,0.9);" +
                "-fx-text-fill: black; -fx-font-size: " + backFontSize + "; -fx-font-weight: bold;" +
                "-fx-background-radius: 20; -fx-border: none;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 8, 0, 0, 3);";
//        String backBase  = "-fx-background-color: linear-gradient(to bottom, #B51D1D 0%, #E7A0A0 100%);" +
//                "-fx-text-fill: white; -fx-font-size: " + backFontSize + "; -fx-font-weight: bold;" +
//                "-fx-background-radius: 20; -fx-border: none;" +
//                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 2);";
//        String backHover = "-fx-background-color: linear-gradient(to bottom, #E7A0A0 0%, #B51D1D 100%);" +
//                "-fx-text-fill: white; -fx-font-size: " + backFontSize + "; -fx-font-weight: bold;" +
//                "-fx-background-radius: 20; -fx-border: none;" +
//                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 8, 0, 0, 3);";
        String menuBase  = "-fx-background-color: linear-gradient(to bottom, #16A085 0%, #1ABC9C 100%);" +
                "-fx-text-fill: white; -fx-font-size: " + menuFontSize + "; -fx-font-weight: bold;" +
                "-fx-background-radius: 15; -fx-border: none;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 2);";
        String menuHover = "-fx-background-color: linear-gradient(to bottom, #1ABC9C 0%, #16A085 100%);" +
                "-fx-text-fill: white; -fx-font-size: " + menuFontSize + "; -fx-font-weight: bold;" +
                "-fx-background-radius: 15; -fx-border: none;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 8, 0, 0, 3);";

        if (isBackButton) {
            button.setStyle(backBase);
            button.setOnMouseEntered(e -> button.setStyle(backHover));
            button.setOnMouseExited(e  -> button.setStyle(backBase));
        } else {
            button.setStyle(menuBase);
            button.setOnMouseEntered(e -> button.setStyle(menuHover));
            button.setOnMouseExited(e  -> button.setStyle(menuBase));
        }
        return button;
    }

    /**
     * Time-control button (e.g. "3+0"). No selection logic — caller handles that.
     */
    public static Button createTimeButton(String text) {
        Button button = new Button(text);
        button.setPrefSize(80, 40);
        button.setStyle(getUnselectedTimeStyle());
        return button;
    }

    public static String getUnselectedTimeStyle() {
        return "-fx-background-color: rgba(255,255,255,0.12);" +
                "-fx-text-fill: #B8D4E8; -fx-font-size: 16px; -fx-font-weight: 900;" +
                "-fx-font-family: 'Arial Black'; -fx-background-radius: 5; -fx-border: none;" +
                "-fx-effect: innershadow(gaussian, rgba(0,0,0,0.3), 4, 0, 0, 2);";
    }

    public static String getSelectedTimeStyle() {
        return "-fx-background-color: rgba(135,206,235,0.35);" +
                "-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: 900;" +
                "-fx-font-family: 'Arial Black'; -fx-background-radius: 5;" +
                "-fx-border-color: #87CEEB; -fx-border-width: 1; -fx-border-radius: 5;" +
                "-fx-effect: dropshadow(gaussian, rgba(135,206,235,0.6), 8, 0, 0, 3);" +
                "-fx-scale-x: 1.02; -fx-scale-y: 1.02;";
    }

//    public static String getUnselectedTimeStyle() {
//        return "-fx-background-color: linear-gradient(to bottom, #e0e0e0 0%, #d0d0d0 100%);" +
//                "-fx-text-fill: #333333; -fx-font-size: 16px; -fx-font-weight: 900;" +
//                "-fx-font-family: 'Arial Black'; -fx-background-radius: 5; -fx-border: none;" +
//                "-fx-effect: innershadow(gaussian, rgba(0,0,0,0.3), 4, 0, 0, 2);";
//    }
//
//    public static String getSelectedTimeStyle() {
//        return "-fx-background-color: linear-gradient(to bottom, #2C3E50 0%, #34495E 100%);" +
//                "-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: 900;" +
//                "-fx-font-family: 'Arial Black'; -fx-background-radius: 5; -fx-border: none;" +
//                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 8, 0, 0, 3);" +
//                "-fx-scale-x: 1.02; -fx-scale-y: 1.02;";
//    }

    /**
     * Game mode toggle button (Multiplayer / VS Computer).
     */
    public static Button createGameModeButton(String text, boolean isSelected) {
        Button button = new Button(text);
        button.setPrefSize(150, 43);
        button.setStyle(isSelected ? gameModeSelectedStyle() : gameModeUnselectedStyle());
        return button;
    }

    public static void setGameModeSelected(Button selected, Button other) {
        selected.setStyle(gameModeSelectedStyle());
        other.setStyle(gameModeUnselectedStyle());
    }

    private static String gameModeSelectedStyle() {
        return "-fx-background-color: linear-gradient(to bottom, #00B0FF 0%, #00AEFF 100%);" +
                "-fx-text-fill: white; -fx-font-size: 14; -fx-font-weight: bold;" +
                "-fx-background-radius: 5 0 0 5; -fx-border-width: 1 0 1 1; -fx-border-color: #666;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 2);";
    }

    private static String gameModeUnselectedStyle() {
        return "-fx-background-color: linear-gradient(to bottom, #e0e0e0 0%, #d0d0d0 100%);" +
                "-fx-text-fill: #666; -fx-font-size: 14; -fx-font-weight: bold;" +
                "-fx-background-radius: 0 5 5 0; -fx-border-width: 1 1 1 0; -fx-border-color: #666;" +
                "-fx-effect: innershadow(gaussian, rgba(0,0,0,0.3), 3, 0, 0, 1);";
    }

    // ==================== TOP BAR ====================

    /**
     * Builds the ← / Main Menu top bar with unstyled action slots.
     * MainFX sets .setOnAction() on the returned buttons itself.
     */
    public static Button createBackButton() {
        return createNavButton("←", 60, 30, true);
    }

    public static Button createMainMenuButton() {
        return createNavButton("Main Menu", 120, 40, false);
    }

    public static HBox createTopBar(Button backBtn, Button mainMenuBtn) {
        HBox topBar = new HBox();
        topBar.setPadding(new Insets(20, 20, 20, 20));
        topBar.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        topBar.getChildren().addAll(backBtn, spacer, mainMenuBtn);
        return topBar;
    }

    /**
     * Wraps a top bar and a centred title into a StackPane.
     */
    public static StackPane createTopContainer(HBox topBar, String titleText, String titleStyle) {
        Label title = new Label(titleText);
        title.setStyle(titleStyle);
        StackPane container = new StackPane();
        container.getChildren().addAll(topBar, title);
        StackPane.setAlignment(title, Pos.CENTER);
        return container;
    }

    // ==================== TIME CONTROL ====================

    /**
     * Creates a vertical column of time-control buttons.
     * MainFX sets .setOnAction() on each button to handle selection logic.
     */
    public static VBox createTimeColumn(String... labels) {
        VBox col = new VBox(10);
        col.setAlignment(Pos.CENTER);
        for (String label : labels) {
            col.getChildren().add(createTimeButton(label));
        }
        return col;
    }

    /**
     * Builds the full time control section (title label + 3 columns).
     * Returns the section. MainFX iterates the columns' children to wire actions.
     */
//    public static VBox createTimeSection() {
//        VBox timeSection = new VBox(20);
//        timeSection.setAlignment(Pos.CENTER);
//        timeSection.setMaxWidth(400);
//        timeSection.setMinHeight(250);
//        timeSection.setStyle(
//                "-fx-background-color: linear-gradient(to bottom, #181717 0%, #b3b0b0 50%, #181717 100%);" +
//                        "-fx-padding: 20; -fx-background-radius: 10;"
//        );
//
//        Label timeLabel = new Label("Select Time Control");
//        timeLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: #FFFFFF;");
//
//        HBox timeOptionsBox = new HBox(30);
//        timeOptionsBox.setAlignment(Pos.CENTER);
//        timeOptionsBox.getChildren().addAll(
//                createTimeColumn("3",  "3+3",  "3+5"),
//                createTimeColumn("5+0",  "5+3",  "5+5"),
//                createTimeColumn("10+0", "10+3", "10+5")
//        );
//
//        timeSection.getChildren().addAll(timeLabel, timeOptionsBox);
//        return timeSection;
//    }

    public static VBox createTimeSection() {
        VBox timeSection = new VBox(20);
        timeSection.setAlignment(Pos.CENTER);
        timeSection.setMaxWidth(400);
        timeSection.setMinHeight(250);
        timeSection.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #0a2a4a 0%, #1a5a8a 50%, #0a2a4a 100%);" +
                        "-fx-padding: 20; -fx-background-radius: 10;" +
                        "-fx-border-color: rgba(135,206,235,0.4); -fx-border-width: 1; -fx-border-radius: 10;"
        );

        Label timeLabel = new Label("Select Time Control");
        timeLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: #E8F4FD;");

        HBox timeOptionsBox = new HBox(30);
        timeOptionsBox.setAlignment(Pos.CENTER);
        timeOptionsBox.getChildren().addAll(
                createTimeColumn("3+0",   "3+3",  "3+5"),
                createTimeColumn("5+0", "5+3",  "5+5"),
                createTimeColumn("10+0","10+3", "10+5")
        );

        timeSection.getChildren().addAll(timeLabel, timeOptionsBox);
        return timeSection;
    }

    // ==================== PLAYER SETUP SECTION ====================

    /**
     * Result wrapper — carries the section node and all its input fields.
     * Mirrors the pattern of returning structured data from a factory method.
     */

    public static Popup createErrorPopup(Window window) {
        Popup popup = new Popup();
        popup.setAutoHide(false);
        popup.setHideOnEscape(false);

        Label label = new Label("");
        label.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-family: 'Arial Black';" +
                        "-fx-text-fill: #FF9999;" +
                        "-fx-text-alignment: center;"
        );
        label.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        popup.getProperties().put("label", label);

        VBox content = new VBox();
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(12, 24, 12, 24));
        content.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #7B0000 0%, #2c0000 100%);" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: #FF4444;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 10;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 10, 0, 0, 4);" +
                        "-fx-opacity: 0.65;"
        );
        content.getChildren().add(label);
        popup.getContent().add(content);

        popup.setOnShown(e -> {
            popup.setX(window.getX() + (window.getWidth()  - popup.getWidth())  / 2);
            popup.setY(window.getY() + 130);

            addPopupWindowListeners(
                    popup, window,
                    (window.getWidth()  - popup.getWidth())  / 2,
                    300
            );
        });

        return popup;
    }

    public static void showErrorPopup(Popup errPop, String txt, Window window) {
        javafx.application.Platform.runLater(() -> {
            ((Label) errPop.getProperties().get("label")).setText(txt);
            errPop.show(window);
        });

        new Thread(() -> {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                System.out.println("Error Popup not Shown");
            }
            javafx.application.Platform.runLater(errPop::hide);
        }).start();
    }

    public static class PlayerSectionResult {
        public final VBox        section;
        public final TextField   whiteNameField;
        public final TextField   blackNameField;
        public final ToggleGroup whiteTypeGroup;
        public final ToggleGroup blackTypeGroup;

        public PlayerSectionResult(VBox section,
                                   TextField whiteNameField, TextField blackNameField,
                                   ToggleGroup whiteTypeGroup, ToggleGroup blackTypeGroup) {
            this.section        = section;
            this.whiteNameField = whiteNameField;
            this.blackNameField = blackNameField;
            this.whiteTypeGroup = whiteTypeGroup;
            this.blackTypeGroup = blackTypeGroup;
        }
    }

    /**
     * Builds the White / Black player name + type input section.
     * Returns a result object containing the section node and all input field refs.
     * MainFX reads the fields to get player names when starting a game.
     */
//    public static PlayerSectionResult createMultiplayerSection() {
//        VBox section = new VBox(15);
//        section.setMaxWidth(400);
//        section.setStyle(
//                "-fx-background-color: linear-gradient(to bottom, #181717 0%, #b3b0b0 50%, #181717 100%);" +
//                        "-fx-padding: 5; -fx-background-radius: 10;"
//        );
//
//        HBox playersBox = new HBox(0);
//        playersBox.setAlignment(Pos.CENTER);
//
//        // ── White ──────────────────────────────────────────────────────
//        VBox whiteBox = new VBox(10);
//        whiteBox.setAlignment(Pos.TOP_CENTER);
//        whiteBox.setStyle("-fx-background-color: rgba(255,255,255,0.1); -fx-padding: 15;");
//        whiteBox.setPrefWidth(250);
//
//        HBox whiteHeader = new HBox(10);
//        whiteHeader.setAlignment(Pos.CENTER);
//        Label whiteKing  = new Label("♔");
//        whiteKing.setStyle("-fx-font-size: 36; -fx-text-fill: white; -fx-effect: dropshadow(gaussian, black, 3, 0, 0, 2);");
//        Label whiteTitle = new Label("White");
//        whiteTitle.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: white;");
//        whiteHeader.getChildren().addAll(whiteKing, whiteTitle);
//
//        ToggleGroup whiteTypeGroup   = new ToggleGroup();
//        RadioButton newWhiteBtn      = new RadioButton("New Player");
//        RadioButton existingWhiteBtn = new RadioButton("Existing Player");
//        newWhiteBtn.setToggleGroup(whiteTypeGroup);
//        newWhiteBtn.setSelected(true);
//        existingWhiteBtn.setToggleGroup(whiteTypeGroup);
//        styleRadioButton(newWhiteBtn);
//        styleRadioButton(existingWhiteBtn);
//
//        VBox whiteRadioBox = new VBox(8);
//        whiteRadioBox.setAlignment(Pos.CENTER_LEFT);
//        whiteRadioBox.setPadding(new Insets(5, 0, 5, 0));
//        whiteRadioBox.getChildren().addAll(newWhiteBtn, existingWhiteBtn);
//
//        TextField whiteNameField = new TextField();
//        whiteNameField.setPromptText("Player name");
//        whiteNameField.setPrefWidth(200);
//        styleTextField(whiteNameField);
//
//        whiteBox.getChildren().addAll(whiteHeader, whiteRadioBox, whiteNameField);
//
//        // ── Black ──────────────────────────────────────────────────────
//        VBox blackBox = new VBox(10);
//        blackBox.setAlignment(Pos.TOP_CENTER);
//        blackBox.setStyle("-fx-background-color: rgba(0,0,0,0.1); -fx-padding: 15;");
//        blackBox.setPrefWidth(250);
//
//        HBox blackHeader = new HBox(10);
//        blackHeader.setAlignment(Pos.CENTER);
//        Label blackKing  = new Label("♚");
//        blackKing.setStyle("-fx-font-size: 36; -fx-text-fill: black; -fx-effect: dropshadow(gaussian, white, 3, 0, 0, 2);");
//        Label blackTitle = new Label("Black");
//        blackTitle.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: black;");
//        blackHeader.getChildren().addAll(blackKing, blackTitle);
//
//        ToggleGroup blackTypeGroup   = new ToggleGroup();
//        RadioButton newBlackBtn      = new RadioButton("New Player");
//        RadioButton existingBlackBtn = new RadioButton("Existing Player");
//        newBlackBtn.setToggleGroup(blackTypeGroup);
//        newBlackBtn.setSelected(true);
//        existingBlackBtn.setToggleGroup(blackTypeGroup);
//        styleRadioButton(newBlackBtn);
//        styleRadioButton(existingBlackBtn);
//
//        VBox blackRadioBox = new VBox(8);
//        blackRadioBox.setAlignment(Pos.CENTER_LEFT);
//        blackRadioBox.setPadding(new Insets(5, 0, 5, 0));
//        blackRadioBox.getChildren().addAll(newBlackBtn, existingBlackBtn);
//
//        TextField blackNameField = new TextField();
//        blackNameField.setPromptText("Player name");
//        blackNameField.setPrefWidth(200);
//        styleTextField(blackNameField);
//
//        blackBox.getChildren().addAll(blackHeader, blackRadioBox, blackNameField);
//
//        playersBox.getChildren().addAll(whiteBox, blackBox);
//        section.getChildren().add(playersBox);
//
//        return new PlayerSectionResult(section, whiteNameField, blackNameField,
//                whiteTypeGroup, blackTypeGroup);
//    }

    public static PlayerSectionResult createMultiplayerSection() {
        VBox section = new VBox(15);
        section.setMaxWidth(400);
        section.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #0a2a4a 0%, #1a5a8a 50%, #0a2a4a 100%);" +
                        "-fx-padding: 5; -fx-background-radius: 10;" +
                        "-fx-border-color: rgba(135,206,235,0.4); -fx-border-width: 1; -fx-border-radius: 10;"
        );

        HBox playersBox = new HBox(0);
        playersBox.setAlignment(Pos.CENTER);

        // ── White ──────────────────────────────────────────────────────
        VBox whiteBox = new VBox(10);
        whiteBox.setAlignment(Pos.TOP_CENTER);
        whiteBox.setStyle("-fx-background-color: rgba(255,255,255,0.15); -fx-padding: 15;");
        whiteBox.setPrefWidth(250);

        HBox whiteHeader = new HBox(10);
        whiteHeader.setAlignment(Pos.CENTER);
        Label whiteKing  = new Label("♔");
        whiteKing.setStyle("-fx-font-size: 36; -fx-text-fill: white; -fx-effect: dropshadow(gaussian, #87CEEB, 4, 0, 0, 2);");
        Label whiteTitle = new Label("White");
        whiteTitle.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: #E8F4FD;");
        whiteHeader.getChildren().addAll(whiteKing, whiteTitle);

        ToggleGroup whiteTypeGroup   = new ToggleGroup();
        RadioButton newWhiteBtn      = new RadioButton("New Player");
        RadioButton existingWhiteBtn = new RadioButton("Existing Player");
        newWhiteBtn.setToggleGroup(whiteTypeGroup);
        newWhiteBtn.setSelected(true);
        existingWhiteBtn.setToggleGroup(whiteTypeGroup);
        styleRadioButton(newWhiteBtn);
        styleRadioButton(existingWhiteBtn);

        VBox whiteRadioBox = new VBox(8);
        whiteRadioBox.setAlignment(Pos.CENTER_LEFT);
        whiteRadioBox.setPadding(new Insets(5, 0, 5, 0));
        whiteRadioBox.getChildren().addAll(newWhiteBtn, existingWhiteBtn);

        TextField whiteNameField = new TextField();
        whiteNameField.setPromptText("Player name");
        whiteNameField.setPrefWidth(200);
        styleTextField(whiteNameField, true);

        whiteBox.getChildren().addAll(whiteHeader, whiteRadioBox, whiteNameField);

        // ── Black ──────────────────────────────────────────────────────
        VBox blackBox = new VBox(10);
        blackBox.setAlignment(Pos.TOP_CENTER);
        blackBox.setStyle("-fx-background-color: rgba(4, 13, 48, 0.7); -fx-padding: 15;");
        blackBox.setPrefWidth(250);

        HBox blackHeader = new HBox(10);
        blackHeader.setAlignment(Pos.CENTER);
        Label blackKing  = new Label("♚");
        blackKing.setStyle("-fx-font-size: 36; -fx-text-fill: #0a1a2e; -fx-effect: dropshadow(gaussian, #87CEEB, 4, 0, 0, 2);");
        Label blackTitle = new Label("Black");
        blackTitle.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: #B8D4E8;");
        blackHeader.getChildren().addAll(blackKing, blackTitle);

        ToggleGroup blackTypeGroup   = new ToggleGroup();
        RadioButton newBlackBtn      = new RadioButton("New Player");
        RadioButton existingBlackBtn = new RadioButton("Existing Player");
        newBlackBtn.setToggleGroup(blackTypeGroup);
        newBlackBtn.setSelected(true);
        existingBlackBtn.setToggleGroup(blackTypeGroup);
        styleRadioButton(newBlackBtn);
        styleRadioButton(existingBlackBtn);

        VBox blackRadioBox = new VBox(8);
        blackRadioBox.setAlignment(Pos.CENTER_LEFT);
        blackRadioBox.setPadding(new Insets(5, 0, 5, 0));
        blackRadioBox.getChildren().addAll(newBlackBtn, existingBlackBtn);

        TextField blackNameField = new TextField();
        blackNameField.setPromptText("Player name");
        blackNameField.setPrefWidth(200);
        styleTextField(blackNameField, false);

        blackBox.getChildren().addAll(blackHeader, blackRadioBox, blackNameField);

        playersBox.getChildren().addAll(whiteBox, blackBox);
        section.getChildren().add(playersBox);

        return new PlayerSectionResult(section, whiteNameField, blackNameField,
                whiteTypeGroup, blackTypeGroup);
    }


    // ==================== RULEBOOK ====================

    public static String getRulebookNavButtonStyle() {
        return "-fx-background-color: linear-gradient(to bottom, #4A4A4A 0%, #2A2A2A 100%);" +
                "-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;" +
                "-fx-padding: 10px 25px; -fx-background-radius: 25; -fx-border-radius: 25;" +
                "-fx-border-color: #888; -fx-border-width: 1;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 5, 0, 0, 2);";
    }

    public static String getRulebookOptionButtonStyle() {
        return "-fx-background-color: linear-gradient(to bottom, #4A4A4A 0%, #2A2A2A 100%);" +
                "-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;" +
                "-fx-background-radius: 15; -fx-border-radius: 15; -fx-border-color: #888;" +
                "-fx-border-width: 2; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 5, 0, 0, 2);";
    }

    /**
     * Creates a configured ImageView for displaying rulebook page images.
     */
    public static ImageView createRulebookImageView() {
        ImageView imageView = new ImageView();
        imageView.setPreserveRatio(true);
        imageView.setFitWidth(900);
        imageView.setFitHeight(650);
        return imageView;
    }

    /**
     * Loads a rulebook page image into an ImageView.
     */
    public static void loadRulebookImage(ImageView imageView, String resourcePath) {
        try {
            Image image = new Image(resourcePath);
            imageView.setImage(image.isError() ? null : image);
        } catch (Exception e) {
            imageView.setImage(null);
        }
    }

    /**
     * Page indicator label for the rulebook viewer.
     */
    public static Label createPageIndicatorLabel() {
        Label label = new Label();
        label.setStyle(
                "-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;" +
                        "-fx-effect: dropshadow(gaussian, black, 3, 0, 0, 2);"
        );
        return label;
    }

    /**
     * Navigation row at the bottom of the rulebook viewer.
     */
    public static HBox createRulebookNavBox(Button prevButton, Label pageIndicator,
                                            Button nextButton) {
        HBox navBox = new HBox(10);
        navBox.setAlignment(Pos.CENTER);
        navBox.setPadding(new Insets(20, 0, 30, 0));
        navBox.getChildren().addAll(prevButton, pageIndicator, nextButton);
        return navBox;
    }

    // ==================== ABOUT US ====================

    /**
     * Builds a single team member card (photo + name + role label).
     */
    public static VBox createTeamMember(String imagePath, String name, String role) {
        VBox member = new VBox(3);
        member.setAlignment(Pos.CENTER);
        member.setPrefWidth(120);

        try {
            ImageView memberImage = new ImageView(new Image(imagePath));
            memberImage.setFitWidth(100);
            memberImage.setFitHeight(100);
            memberImage.setPreserveRatio(true);

            Circle clip = new Circle(50, 50, 50);
            memberImage.setClip(clip);
            memberImage.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 5, 0, 0, 2);");

            Label nameLabel = new Label(name);
            nameLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #333;");
            nameLabel.setPadding(new Insets(5, 5, 0, 5));

            Label roleLabel = new Label(role);
            roleLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #00A020; -fx-font-style: italic;");
            roleLabel.setPadding(new Insets(0, 5, 5, 5));

            member.getChildren().addAll(memberImage, nameLabel, roleLabel);
        } catch (Exception e) {
            Circle placeholder = new Circle(50);
            placeholder.setFill(Color.LIGHTGRAY);
            placeholder.setStroke(Color.GRAY);
            placeholder.setStrokeWidth(2);
            member.getChildren().add(placeholder);
        }

        return member;
    }

    // ==================== FORM STYLING ====================

    public static void styleRadioButton(RadioButton rb) {
        rb.setStyle(
                "-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;" +
                        "-fx-padding: 5 0 5 0;"
        );
    }

//    public static void styleTextField(TextField tf) {
//        tf.setStyle(
//                "-fx-background-color: #333; -fx-text-fill: white; -fx-prompt-text-fill: #aaa;" +
//                        "-fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 5;" +
//                        "-fx-border-color: #666; -fx-border-width: 2; -fx-border-radius: 5; -fx-padding: 8;"
//        );
//    }
    public static void styleTextField(TextField tf, boolean isWhite) {
        if (isWhite) {
            tf.setStyle(
                    "-fx-background-color: rgba(255,255,255,0.15);" +
                            "-fx-text-fill: white;" +
                            "-fx-prompt-text-fill: rgba(255,255,255,0.5);" +
                            "-fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 5;" +
                            "-fx-border-color: rgba(135,206,235,0.6); -fx-border-width: 2;" +
                            "-fx-border-radius: 5; -fx-padding: 8;"
            );
        } else {
            tf.setStyle(
                    "-fx-background-color: rgba(0,40,80,0.4);" +
                            "-fx-text-fill: #B8D4E8;" +
                            "-fx-prompt-text-fill: rgba(135,206,235,0.5);" +
                            "-fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 5;" +
                            "-fx-border-color: rgba(135,206,235,0.3); -fx-border-width: 2;" +
                            "-fx-border-radius: 5; -fx-padding: 8;"
            );
        }
    }

    // Settings
    // ==================== SETTINGS PAGE ====================

    public static VBox createSettingsContainer() {
        VBox container = new VBox(18);
        container.setAlignment(Pos.CENTER);
        container.setMaxWidth(420);
        container.setMaxHeight(450);
        container.setPadding(new Insets(30, 35, 30, 35));
        container.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #1a1a2e 0%, #2d2d44 50%, #1a1a2e 100%);" +
                        "-fx-background-radius: 18;" +
                        "-fx-border-color: linear-gradient(to bottom, #C0C0C0, #707070);" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 18;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 20, 0, 0, 6);"
        );
        return container;
    }

    public static Label createSettingsTitle() {
        Label title = new Label("⚙  SETTINGS");
        title.setStyle(
                "-fx-font-size: 22px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-family: 'Times New Roman';" +
                        "-fx-text-fill: linear-gradient(to bottom, #E8E8E8, #A0A0A0);" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 6, 0, 0, 2);"
        );
        return title;
    }

    public static Region createSettingsDivider() {
        Region line = new Region();
        line.setPrefHeight(1);
        line.setMaxHeight(1);
        line.setMaxWidth(360);
        line.setStyle(
                "-fx-background-color: linear-gradient(" +
                        "to right, transparent 0%, #909090 20%, #909090 80%, transparent 100%);" +
                        "-fx-opacity: 0.5;"
        );
        return line;
    }

    public static HBox createSettingRow(String icon, String labelTxt,
                                        Button yesBtn, Button noBtn) {
        HBox row = new HBox(14);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(6, 0, 6, 0));

        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: #C8C8C8");
        iconLabel.setPrefWidth(30);

        Label text = new Label(labelTxt);
        text.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-family: 'Arial';" +
                        "-fx-text-fill: #C8C8C8;"
        );
        text.setPrefWidth(160);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox btnBox = new HBox(6);
        btnBox.setAlignment(Pos.CENTER);
        btnBox.getChildren().addAll(yesBtn, noBtn);

        row.getChildren().addAll(iconLabel, text, spacer, btnBox);
        return row;
    }

    public static Button createSettingYesButton(boolean isActive) {
        Button btn = new Button("✔");
        btn.setPrefSize(42, 32);
        btn.setStyle(isActive ? settingActiveStyle("#2e7d32") : settingInactiveStyle());
        return btn;
    }

    public static Button createSettingNoButton(boolean isActive) {
        Button btn = new Button("✘");
        btn.setPrefSize(42, 32);
        btn.setStyle(isActive ? settingActiveStyle("#7d2e2e") : settingInactiveStyle());
        return btn;
    }

    public static Button createSettingActionButton(String icon, String txt) {
        Button btn = new Button(icon + "  " + txt);
        btn.setPrefHeight(36);
        btn.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #3a3a5c 0%, #25253d 100%);" +
                        "-fx-text-fill: #C8C8C8;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: #606080;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 8;" +
                        "-fx-cursor: hand;"
        );
        btn.setOnMouseEntered(e -> btn.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #4a4a7c 0%, #35355d 100%);" +
                        "-fx-text-fill: #E0E0E0;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: #8080b0;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 8;" +
                        "-fx-cursor: hand;"
        ));
        btn.setOnMouseExited(e -> btn.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #3a3a5c 0%, #25253d 100%);" +
                        "-fx-text-fill: #C0C0C0;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: #606080;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 8;" +
                        "-fx-cursor: hand;"
        ));
        return btn;
    }

    public static String settingActiveStyle(String color) {
        return "-fx-background-color: " + color + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8;" +
                "-fx-border-color: #ffffff55;" +
                "-fx-border-width: 1;" +
                "-fx-border-radius: 8;" +
                "-fx-cursor: hand;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 4, 0, 0, 2);";
    }

    public static String settingInactiveStyle() {
        return "-fx-background-color: #2a2a3a;" +
                "-fx-text-fill: #666680;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8;" +
                "-fx-border-color: #404055;" +
                "-fx-border-width: 1;" +
                "-fx-border-radius: 8;" +
                "-fx-cursor: hand;";
    }
}
