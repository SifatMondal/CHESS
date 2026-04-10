package ControlFlow;

import ChessModel.*;
import ChessModel.Pieces.*;
import Design.ChessView;
import Design.GameUtils;
import Design.MenuUtils;
import EngineClient.StockfishClient;
import javafx.animation.*;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.stage.Popup;
import javafx.util.Duration;

import java.io.IOException;
import java.util.ArrayList;
import java.util.concurrent.TimeoutException;

public class ComputerGame {  // Undo Move optimize kora baki

    private StockfishClient stockfishClient;
    private final int botElo;
    private final int thinkingTimeMs;

    boolean isPlayerWhite;
    int currentSide;

    // UI Components (created once, reused)
    private Button undoBtn;
    private VBox topPanel;
    private VBox resignBox;

    // Game state
    private final Board board;
    private Box selectedFrom = null;
    private final ChessView chessView;
    private ArrayList<Move> moves;

    // Game Control
    private boolean gameFinished;
    private boolean gameStarted;

    private boolean settingsOpen = false;


    // Popups (created once, reused)
    private Popup whiteFiftyMovePopup;
    private Popup blackFiftyMovePopup;
    private boolean fiftyMovePopupActive = false;

    // UI component references (for updates)
    private HBox moveHistoryBox;
    private ScrollPane moveScrollPane;
    private HBox blackPanel;
    private HBox whitePanel;
    private VBox mainLayout;

    // Listener
    private GameControlListener gameControlListener;

    // ==================== CONSTRUCTOR ====================

    public ComputerGame(boolean isPlayerWhite, int botElo, int thinkingTimeMs) {

        this.isPlayerWhite = isPlayerWhite;
//        if (isPlayerWhite)
        currentSide = 1;
//        else currentSide = 2;
        this.botElo = botElo;
        this.thinkingTimeMs = thinkingTimeMs;

        // Game state initialization
        gameFinished = false;
        gameStarted = false;
        board = new Board();
        moves = new ArrayList<>();

        // Create chess view with default colors
        chessView = GameUtils.createChessView(
                board,
                Color.rgb(240, 217, 181),  // light squares
                Color.rgb(181, 136, 99),   // dark squares
                Color.WHITE,                // white pieces
                Color.BLACK,                // black pieces
                this::handleSquareClick,
                isPlayerWhite
        );
        chessView.updateBoard();


        // Initialize Stockfish client
        stockfishClient = PreLoad.stockfishClient;
        try {

            // Initialize stockfish with Rating
            if (botElo == -1) {
                // Unbeatable mode: disable Elo limiting, use full strength
                stockfishClient.sendCommand("setoption name UCI_LimitStrength value false");
            } else {
                // Normal mode: set the Elo
                stockfishClient.setElo(botElo);
            }

            System.out.println("Bot playing at " + this.botElo + " Elo");

        } catch (IOException e) {
            System.err.println("Failed to start Stockfish: " + e.getMessage());
            e.printStackTrace();
        }


        // Create ALL UI components once
        createUIComponents();

        // Build main layout using stored components
        buildMainLayout();

        if (!isPlayerWhite) completeComputerMove();

        // Store window reference for popup listeners
//        mainWindow = chessView.getScene().getWindow();
    }

    // ==================== INITIALIZATION HELPERS ====================

    private void createUIComponents() {
        // Create move history components
        moveHistoryBox = GameUtils.createMoveHistoryBox();
        moveScrollPane = GameUtils.createMoveScrollPane(moveHistoryBox);

        // Create buttons and STORE them for reuse
        undoBtn = GameUtils.createUndoButton();
        Button exitBtn = GameUtils.createExitButton();
//        Button settingsBtn = MenuUtils.createMenuButton("⚙", 35, 35);

        Button settingsBtn = GameUtils.createSettingsBtn();
        settingsBtn.setOnAction(e -> {
            if (!settingsOpen)
                showIngameSettings();
        });

        exitBtn.setOnAction(e -> {

            // Hide any open popups
            if (whiteFiftyMovePopup != null && whiteFiftyMovePopup.isShowing()) whiteFiftyMovePopup.hide();
            if (blackFiftyMovePopup != null && blackFiftyMovePopup.isShowing()) blackFiftyMovePopup.hide();

            // Notify MainFX to return to menu (optional but recommended)
            if (gameControlListener != null) {
                gameControlListener.onGameExit(this);
            }
        });

        // Set undo action
        undoBtn.setOnAction(e -> handleUndo());

        // Create top panel and STORE it
        topPanel = GameUtils.createTopPanel(
                moveScrollPane, undoBtn, exitBtn,
                settingsBtn, this::handleUndo
        );


        // Create draw/resign buttons

        if (isPlayerWhite) {
            Button whiteResignBtn = GameUtils.createIconButton("🏁", 60, 35);
            whitePanel = GameUtils.createPlayerPanel(
                    false, "Player", whiteResignBtn, () -> handleResign(false)
            );

            //computer side- black
            blackPanel = GameUtils.createComputerPanel(
                    true, "Computer"
            );

            resignBox = (VBox) whitePanel.getChildren().get(2);


        } else {
            Button blackResignBtn = GameUtils.createIconButton("🏁", 60, 35);
            blackPanel = GameUtils.createPlayerPanel(
                    true, "Player", blackResignBtn, () -> handleResign(true)
            );

            //computer side- black
            whitePanel = GameUtils.createComputerPanel(
                    false, "Computer"
            );

            resignBox = (VBox) blackPanel.getChildren().get(2);

        }

        // Create all popups once (with listeners attached)
        createPopups();
    }

    private void createPopups() {

        // Create fifty move popups
        whiteFiftyMovePopup = GameUtils.createFiftyMovePopup(false, () -> {
            closeFiftyMovePopups();
            showResult(1, 24);
        });

        blackFiftyMovePopup = GameUtils.createFiftyMovePopup(true, () -> {
            closeFiftyMovePopups();
            showResult(1, 24);
        });
    }

    private void buildMainLayout() {
        mainLayout = new VBox(0);

        // Set background
        mainLayout.setStyle("-fx-background-image: url('" + PreLoad.GAME_CONTROL_BG_IMG.getUrl() + "');" +
                "-fx-background-size: cover;" +
                "-fx-background-position: center;");

        // Assemble main layout
        VBox spacer = new VBox();
        spacer.setPrefHeight(10);

//        mainLayout.getChildren().addAll(topPanel, spacer, whitePanel);

        HBox boardRow = new HBox();
        boardRow.setAlignment(Pos.CENTER);
        boardRow.setStyle("-fx-background-image: url('" + PreLoad.GAME_BOARD_BG_IMG.getUrl() + "');" +
                "-fx-background-size: cover;" +
                "-fx-background-position: center;");
        boardRow.getChildren().add(chessView);

//        mainLayout.getChildren().addAll(boardRow, blackPanel);

        if (isPlayerWhite)
            mainLayout.getChildren().addAll(topPanel, spacer, blackPanel, boardRow, whitePanel);
        else
            mainLayout.getChildren().addAll(topPanel, spacer, whitePanel, boardRow, blackPanel);
    }

    // ==================== ACTION HANDLERS ====================

    private void handleUndo() {
        if (!moves.isEmpty()) {
            undoLastMove();
        }
        if (!moves.isEmpty()) {
            undoLastMove();
        }
    }

    private void handleResign(boolean isBlack) {
        if (isBlack) showResult(1, 13);
        else showResult(2, 13);
    }

    // ==================== GAME LOGIC METHODS ====================

    private void handleSquareClick(int x, int y) {
        Box clickedBox = new Box(x, y);
        Piece piece = board.board[x][y];

        if (selectedFrom == null) {
            // FIRST CLICK: Select a piece
            if (piece != null && piece.SIDE == currentSide) {
                selectedFrom = clickedBox;
                ArrayList<Box> legalMoves = board.legalMoves(selectedFrom, currentSide);
                chessView.showBoardWithLegalMoves(legalMoves);
                chessView.highlightSquare(x, y, Color.YELLOW);
            }
        } else {
            // SECOND CLICK: Check if it's a legal move
            ArrayList<Box> legalMoves = board.legalMoves(selectedFrom, currentSide);
            boolean isLegalMove = false;

            for (Box move : legalMoves) {
                if (move.x == x && move.y == y) {
                    isLegalMove = true;
                    break;
                }
            }

            if (isLegalMove) {

                if (!gameStarted) {
                    gameStarted = true;
                }

                if (board.board[selectedFrom.x][selectedFrom.y] instanceof Pawn &&
                        (clickedBox.y == 0 || clickedBox.y == 7)) {
                    showPawnPromotion(selectedFrom, clickedBox);
                } else {
                    completeMove(selectedFrom, clickedBox);
                    completeComputerMove();
                }


            }

            chessView.clearHighlights();
            selectedFrom = null;


        }
    }

    private void completeMove(Box from, Box to) {
        int win = board.move(from, to, moves);

        chessView.updateBoard();
        updateMoveHistory();

        showResult(currentSide, win);

        checkFiftyMoveRule();

        currentSide = 3 - currentSide;
        
    }

    private void completeComputerMove() {

        chessView.setDisable(true);
        undoBtn.setVisible(false);
        String fen = board.getFEN(currentSide == 1, moves);

        new Thread(() -> {
            try {
                String bestMove = stockfishClient.getBestMove(fen, thinkingTimeMs);
                if (bestMove != null) {
                    // Process move normally

                    javafx.application.Platform.runLater(() -> {
                        // UI updates happen here

                        Box from = new Box(bestMove.substring(0, 2));
                        Box to = new Box(bestMove.substring(2, 4));

                        if (bestMove.length() == 5) {
                            char promote = bestMove.charAt(bestMove.length() - 1);
                            switch (promote) {
                                case 'q':
                                    promotePawn(1, from, to);
                                    break;
                                case 'r':
                                    promotePawn(2, from, to);
                                    break;
                                case 'n':
                                    promotePawn(3, from, to);
                                    break;
                                case 'b':
                                    promotePawn(4, from, to);
                                    break;
                            }
                        } else {
                            int win = board.move(from, to, moves);

                            chessView.updateBoard();
                            updateMoveHistory();

                            showResult(currentSide, win);

                            checkFiftyMoveRule();

                            currentSide = 3 - currentSide;
                        }

                        chessView.setDisable(false);
                        undoBtn.setVisible(true);

                    });

                }
            } catch (IOException | TimeoutException e) {
                e.printStackTrace();
                // Re-enable board on error too
                javafx.application.Platform.runLater(() -> {
                    chessView.setDisable(false);
                });
            }
        }).start();

    }

    private void checkFiftyMoveRule() {
        if (board.draw50moveCounter >= 100 && !fiftyMovePopupActive) {
            showFiftyMoveDrawPopup();
            resignBox.setVisible(false);

        } else if (fiftyMovePopupActive && board.draw50moveCounter < 100) {
            closeFiftyMovePopups();
            resignBox.setVisible(true);
        }
    }

    private void showPawnPromotion(Box selectedFrom, Box clickedBox) {
        chessView.setBoardDisabled(true);

        Stage popup = GameUtils.createPawnPromotionPopup(
                mainLayout.getScene().getWindow(),
                currentSide,
                choice -> {
                    promotePawn(choice, selectedFrom, clickedBox);
                    chessView.setBoardDisabled(false);
                    completeComputerMove();
                }
        );

        // Set modality to NONE so window controls remain clickable
        popup.initModality(javafx.stage.Modality.NONE);

        // Position in center
        popup.setOnShown(e -> {
            Window mainWindow = mainLayout.getScene().getWindow();
            popup.setX(mainWindow.getX() + (mainWindow.getWidth() - popup.getWidth()) / 2);
            popup.setY(mainWindow.getY() + (mainWindow.getHeight() - popup.getHeight()) / 2);

            // Add listener to follow window
            mainWindow.xProperty().addListener((obs, oldVal, newVal) -> {
                if (popup.isShowing()) {
                    popup.setX(newVal.doubleValue() + (mainWindow.getWidth() - popup.getWidth()) / 2);
                }
            });
            mainWindow.yProperty().addListener((obs, oldVal, newVal) -> {
                if (popup.isShowing()) {
                    popup.setY(newVal.doubleValue() + (mainWindow.getHeight() - popup.getHeight()) / 2);
                }
            });
        });

        popup.show();
    }

    private void promotePawn(int choice, Box selectedFrom, Box clickedBox) {
        board.move(selectedFrom, clickedBox, moves);

        switch (choice) {
            case 1:
                board.board[clickedBox.x][clickedBox.y] = new Queen(currentSide);
                break;
            case 2:
                board.board[clickedBox.x][clickedBox.y] = new Rook(currentSide);
                break;
            case 3:
                board.board[clickedBox.x][clickedBox.y] = new Knight(currentSide);
                break;
            case 4:
                board.board[clickedBox.x][clickedBox.y] = new Bishop(currentSide);
                break;
        }

        Piece newPiece = board.board[clickedBox.x][clickedBox.y];
        if (currentSide == 1) board.whiteValue += newPiece.getValue();
        else board.blackValue += newPiece.getValue();
        moves.getLast().pawnPromotion = newPiece.getName();

        int win = board.checkWin(currentSide, moves);
        board.draw50moveCounter = 0;

        chessView.updateBoard();
        updateMoveHistory();

        showResult(currentSide, win);

        currentSide = 3 - currentSide;
    }

    private void undoLastMove() {
        board.undoLastMove(moves);
        chessView.updateBoard();
        updateMoveHistory();
        selectedFrom = null;
        chessView.clearHighlights();

        checkFiftyMoveRule();

        currentSide = 3 - currentSide;
    }

    // ==================== POPUP METHODS ====================

    private void showFiftyMoveDrawPopup() {
        if (whiteFiftyMovePopup != null && blackFiftyMovePopup != null) {
            Window window = chessView.getScene().getWindow();

            GameUtils.addPopupWindowListeners(whiteFiftyMovePopup, window, 420, 760);
            GameUtils.addPopupWindowListeners(blackFiftyMovePopup, window, 420, 121);

            whiteFiftyMovePopup.show(window, window.getX() + 420, window.getY() + 760);
            blackFiftyMovePopup.show(window, window.getX() + 420, window.getY() + 121);
            fiftyMovePopupActive = true;
        }
    }

    private void closeFiftyMovePopups() {
        if (whiteFiftyMovePopup != null) whiteFiftyMovePopup.hide();
        if (blackFiftyMovePopup != null) blackFiftyMovePopup.hide();
        fiftyMovePopupActive = false;
    }

    private void showResult(int side, int type) {
        if (gameFinished || type == 0) return;

        gameFinished = true;

        resignBox.setVisible(false);
        chessView.updateBoard();

        if (fiftyMovePopupActive) closeFiftyMovePopups();

        String message = getResultMessage(side, type);

        Stage popup = GameUtils.createResultPopup(
                mainLayout.getScene().getWindow(),
                message,
                () -> {
                }, // OK button does nothing
                () -> {
                    if (gameControlListener != null) {
                        gameControlListener.onGameExit(this);
                    }
                }
        );

        // Set modality to NONE so window controls remain clickable
        popup.initModality(javafx.stage.Modality.NONE);

        chessView.setBoardDisabled(true);

        // Position in center and add window listeners
        popup.setOnShown(e -> {
            Window mainWindow = mainLayout.getScene().getWindow();
            popup.setX(mainWindow.getX() + (mainWindow.getWidth() - popup.getWidth()) / 2);
            popup.setY(mainWindow.getY() + (mainWindow.getHeight() - popup.getHeight()) / 2 + 15);

            // Add listeners to follow window
            mainWindow.xProperty().addListener((obs, oldVal, newVal) -> {
                if (popup.isShowing()) {
                    popup.setX(newVal.doubleValue() + (mainWindow.getWidth() - popup.getWidth()) / 2);
                }
            });
            mainWindow.yProperty().addListener((obs, oldVal, newVal) -> {
                if (popup.isShowing()) {
                    popup.setY(newVal.doubleValue() + (mainWindow.getHeight() - popup.getHeight()) / 2 + 15);
                }
            });
        });

        popup.show();
    }

    private String getResultMessage(int side, int type) {
        if (type <= 13) {
            String winner = (type == 12) ?
                    ((side == 2) ? "WHITE" : "BLACK") :
                    ((side == 1) ? "WHITE" : "BLACK");

            String winType;
            if (type == 11) winType = "CHECKMATE";
            else if (type == 12) winType = "TIMEOUT";
            else winType = "RESIGNATION";

            return winner + " wins by " + winType + "!";
        } else {
            return switch (type) {
                case 21 -> "DRAW by STALEMATE!";
                case 22 -> "DRAW by THREEFOLD REPETITION!";
                case 23 -> "DRAW by INSUFFICIENT MATERIAL!";
                case 24 -> "DRAW by 50-MOVE RULE!";
                case 25 -> "DRAW by MUTUAL AGREEMENT";
                default -> "GAME OVER";
            };
        }
    }

    // ==================== UI UPDATE METHODS ====================

    private void updateMoveHistory() {
        moveHistoryBox.getChildren().clear();
        int movePairCounter = 1;
        HBox currentPair = null;

        for (int i = 0; i < moves.size(); i++) {
            Move move = moves.get(i);

            if (i % 2 == 0) {
                currentPair = new HBox(5);
                currentPair.setAlignment(Pos.CENTER_LEFT);

                Text moveNumber = new Text("[" + movePairCounter + "]");
                moveNumber.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");
                currentPair.getChildren().add(moveNumber);

                moveHistoryBox.getChildren().add(currentPair);
                movePairCounter++;
            }

            Text moveText = new Text(move.toString());
            moveText.setStyle("-fx-font-size: 14;");

            currentPair.getChildren().add(moveText);
        }

        // Smooth scroll animation
        Timeline timeline = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(moveScrollPane.hvalueProperty(), moveScrollPane.getHvalue())),
                new KeyFrame(Duration.millis(100), new KeyValue(moveScrollPane.hvalueProperty(), 1.0, Interpolator.EASE_OUT))
        );
        timeline.play();
    }

    private void showIngameSettings() {
        settingsOpen = true;

        // ── Settings card ─────────────────────────────────────────────────
        VBox card = MenuUtils.createSettingsContainer();
        Label title = MenuUtils.createSettingsTitle();

        // ── Close button (top right) ──────────────────────────────────────
        Button closeBtn = new Button("✕");
//        closeBtn.setStyle(
//                "-fx-background-color: transparent;" +
//                        "-fx-text-fill: #909090;" +
//                        "-fx-font-size: 16px;" +
//                        "-fx-font-weight: bold;" +
//                        "-fx-cursor: hand;" +
//                        "-fx-padding: 0 4 0 4;"
//        );
//        closeBtn.setOnMouseEntered(e -> closeBtn.setStyle(
//                "-fx-background-color: transparent;" +
//                        "-fx-text-fill: #ff5555;" +
//                        "-fx-font-size: 16px;" +
//                        "-fx-font-weight: bold;" +
//                        "-fx-cursor: hand;" +
//                        "-fx-padding: 0 4 0 4;"
//        ));
//        closeBtn.setOnMouseExited(e -> closeBtn.setStyle(
//                "-fx-background-color: transparent;" +
//                        "-fx-text-fill: #909090;" +
//                        "-fx-font-size: 16px;" +
//                        "-fx-font-weight: bold;" +
//                        "-fx-cursor: hand;" +
//                        "-fx-padding: 0 4 0 4;"
//        ));

        closeBtn.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.2);" +  // semi-transparent white
                        "-fx-text-fill: #ffffff;" +                          // white text
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;" +
                        "-fx-padding: 0 4 0 4;" +
                        "-fx-background-radius: 3;" +
                        "-fx-border: none;"
        );
        closeBtn.setOnMouseEntered(e -> closeBtn.setStyle(
                "-fx-background-color: #7d2e2e;" +  // more opaque on hover
                        "-fx-text-fill: #ffffff;" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;" +
                        "-fx-padding: 0 4 0 4;" +
                        "-fx-background-radius: 3;" +
                        "-fx-border: none;"
        ));
        closeBtn.setOnMouseExited(e -> closeBtn.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.2);" +
                        "-fx-text-fill: #ffffff;" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;" +
                        "-fx-padding: 0 4 0 4;" +
                        "-fx-background-radius: 3;" +
                        "-fx-border: none;"
        ));

        HBox titleBar = new HBox();
        titleBar.setAlignment(Pos.CENTER);
        Region titleSpacer = new Region();
        HBox.setHgrow(titleSpacer, Priority.ALWAYS);
        titleBar.getChildren().addAll(title, titleSpacer, closeBtn);

        // ── Sound ─────────────────────────────────────────────────────────
        Button soundOn = MenuUtils.createSettingYesButton(MainFX.soundEnabled);
        Button soundOff = MenuUtils.createSettingNoButton(!MainFX.soundEnabled);
        soundOn.setOnAction(e -> {
            ControlFlow.MainFX.soundEnabled = true;
            soundOn.setStyle(MenuUtils.settingActiveStyle("#2e7d32"));
            soundOff.setStyle(MenuUtils.settingInactiveStyle());
        });
        soundOff.setOnAction(e -> {
            ControlFlow.MainFX.soundEnabled = false;
            soundOff.setStyle(MenuUtils.settingActiveStyle("#7d2e2e"));
            soundOn.setStyle(MenuUtils.settingInactiveStyle());
        });
        HBox soundRow = MenuUtils.createSettingRow("🔊", "Sound", soundOn, soundOff);

        // ── Flip Board ────────────────────────────────────────────────────
        Button flipOn = MenuUtils.createSettingYesButton(MainFX.isBoardFlip);
        Button flipOff = MenuUtils.createSettingNoButton(!MainFX.isBoardFlip);
        flipOn.setOnAction(e -> {
            MainFX.isBoardFlip = true;
            flipOn.setStyle(MenuUtils.settingActiveStyle("#2e7d32"));
            flipOff.setStyle(MenuUtils.settingInactiveStyle());
        });
        flipOff.setOnAction(e -> {
            MainFX.isBoardFlip = false;
            flipOff.setStyle(MenuUtils.settingActiveStyle("#7d2e2e"));
            flipOn.setStyle(MenuUtils.settingInactiveStyle());
        });
        HBox flipRow = MenuUtils.createSettingRow("🔄", "Flip Board", flipOn, flipOff);

        // ── Highlight Last Move ───────────────────────────────────────────
        Button hlOn = MenuUtils.createSettingYesButton(MainFX.highlightLastMove);
        Button hlOff = MenuUtils.createSettingNoButton(!MainFX.highlightLastMove);
        hlOn.setOnAction(e -> {
            MainFX.highlightLastMove = true;
            hlOn.setStyle(MenuUtils.settingActiveStyle("#2e7d32"));
            hlOff.setStyle(MenuUtils.settingInactiveStyle());
        });
        hlOff.setOnAction(e -> {
            MainFX.highlightLastMove = false;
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
                titleBar,
                MenuUtils.createSettingsDivider(),
                soundRow,
                MenuUtils.createSettingsDivider(),
                flipRow,
                MenuUtils.createSettingsDivider(),
                hlRow,
                MenuUtils.createSettingsDivider(),
                themeRow
        );

        // ── Show as popup ─────────────────────────────────────────────────
        Popup popup = new Popup();
        popup.setAutoHide(false);
        popup.setHideOnEscape(true);
        popup.getContent().add(card);

        closeBtn.setOnAction(e -> {
                    settingsOpen = false;
                    popup.hide();
                }
        );

        Window window = mainLayout.getScene().getWindow();

        popup.setOnShown(e -> {
            // center on window
            popup.setX(window.getX() + (window.getWidth() - popup.getWidth()) / 2);
            popup.setY(window.getY() + (window.getHeight() - popup.getHeight()) / 2 + 50);

            // block board clicks while open
            chessView.setBoardDisabled(true);

            // follow window move/minimize
            GameUtils.addPopupWindowListeners(
                    popup, window,
                    (window.getWidth() - popup.getWidth()) / 2,
                    (window.getHeight() - popup.getHeight()) / 2 + 50
            );
        });

        popup.setOnHidden(e -> chessView.setBoardDisabled(false));

        popup.show(window);
    }


    // ==================== GETTERS & SETTERS ====================

    public VBox getMainLayout() {
        return mainLayout;
    }

    public void setGameControlListener(GameControlListener listener) {
        this.gameControlListener = listener;
    }
}
