package ControlFlow;

import ChessModel.*;
import ChessModel.Pieces.*;
import Design.ChessView;
import Design.GameUtils;
import Design.MenuUtils;
import PlayerStats.Player;
import javafx.animation.*;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.stage.Popup;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.Objects;
import java.util.Timer;
import java.util.TimerTask;

public class MultiplayerGame {

    // UI Components (created once, reused)
    private Button pauseBtn;
    private Button undoBtn;
    private VBox topPanel;
    private VBox whiteOfferDrawBox;
    private VBox blackOfferDrawBox;
    private VBox whiteResignBox;
    private VBox blackResignBox;

    // Game state
    private final Board board;
    private int currentSide = 1; // 1 = White, 2 = Black
    private Box selectedFrom = null;
    private final ChessView chessView;
    private ArrayList<Move> moves;
    private boolean settingsOpen = false;

    // Player data
    public ArrayList<Player> players;
    private final Player whitePlayer;
    private final Player blackPlayer;

    // Time control
    private final int minute;
    private final int increment;
    private boolean gameFinished;
    private boolean gameStarted;
    private Timer timer;
    private TimerTask task;
    private double whiteTime;
    private double blackTime;
    private boolean timePause;

    // Popups (created once, reused)
    private Popup whiteDrawPopup;
    private Popup blackDrawPopup;
    private Popup whiteFiftyMovePopup;
    private Popup blackFiftyMovePopup;
    private boolean fiftyMovePopupActive = false;

    // UI component references (for updates)
    private HBox moveHistoryBox;
    private ScrollPane moveScrollPane;
    private HBox blackPanel;
    private HBox whitePanel;
    private Label blackClockLabel;
    private Label whiteClockLabel;
    private HBox whiteTimeContainer;
    private HBox blackTimeContainer;
    private VBox mainLayout;

    // Listener
    private GameControlListener gameControlListener;

    // ==================== CONSTRUCTOR ====================

    public MultiplayerGame(String timeString, ArrayList<Player> players, Player whitePlayer, Player blackPlayer) {
        // Initialize player data
        this.players = players;
        this.whitePlayer = whitePlayer;
        this.blackPlayer = blackPlayer;

        // Parse time control
        int plusIndex = timeString.indexOf('+');
        minute = Integer.parseInt(timeString.substring(0, plusIndex));
        increment = Integer.parseInt(timeString.substring(plusIndex + 1));

        // Game state initialization
        gameFinished = false;
        gameStarted = false;
        board = new Board();
        moves = new ArrayList<>();

        // Time initialization
        whiteTime = minute * 60;
        blackTime = minute * 60;
        timePause = true;

        // Create chess view with default colors
        chessView = GameUtils.createChessView(
                board,
                Color.rgb(240, 217, 181),  // light squares
                Color.rgb(181, 136, 99),   // dark squares
                Color.WHITE,                // white pieces
                Color.BLACK,                // black pieces
                this::handleSquareClick,
                true
        );
        chessView.updateBoard();

        // Create ALL UI components once
        createUIComponents();

        // Set up timer
        setupTimer();

        // Build main layout using stored components
        buildMainLayout();

        // Store window reference for popup listeners
//        mainWindow = chessView.getScene().getWindow();
    }

    private void setupTimer() {
        timer = new Timer();
        task = new TimerTask() {
            public void run() {
                javafx.application.Platform.runLater(() -> {
                    if (!timePause && !gameFinished) {
                        if (currentSide == 1) {
                            whiteTime -= 0.001;
                            updateClock(GameUtils.formatTime(whiteTime), true);
                            if (whiteTime <= 0) {
                                timer.cancel();
                                showResult(currentSide, 12);
                            }
                        } else {
                            blackTime -= 0.001;
                            updateClock(GameUtils.formatTime(blackTime), false);
                            if (blackTime <= 0) {
                                timer.cancel();
                                showResult(currentSide, 12);
                            }
                        }
                    }
                    if (gameFinished) timer.cancel();
                });
            }
        };
    }

    private void createUIComponents() {
        // Create move history components
        moveHistoryBox = GameUtils.createMoveHistoryBox();
        moveScrollPane = GameUtils.createMoveScrollPane(moveHistoryBox);

        // Create buttons and STORE them for reuse
        undoBtn = GameUtils.createUndoButton();
        Button exitBtn = GameUtils.createExitButton();
        pauseBtn = GameUtils.createPauseButton();
//        Button settingsBtn = MenuUtils.createMenuButton("⚙", 30, 30);
        Button settingsBtn = GameUtils.createSettingsBtn();

        settingsBtn.setOnAction(e -> {
            if(!settingsOpen)
                showIngameSettings();
        });

        pauseBtn.setOnAction(e -> {
            if (!timePause) {
                pauseBtn.setText("▶");
                timePause = true;  // Pause the timer
            } else {
                pauseBtn.setText("||");
                timePause = false;  // Resume the timer
            }
        });

        exitBtn.setOnAction(e -> {

            // Stop the timer to prevent memory leaks
            if (timer != null) {
                timer.cancel();
                timer = null;
            }

            // Hide any open popups
            if (whiteDrawPopup != null && whiteDrawPopup.isShowing()) whiteDrawPopup.hide();
            if (blackDrawPopup != null && blackDrawPopup.isShowing()) blackDrawPopup.hide();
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
                moveHistoryBox, moveScrollPane, undoBtn, exitBtn,
                pauseBtn, settingsBtn, this::handleUndo
        );

        // Create time labels and containers
        whiteClockLabel = GameUtils.createTimeLabel(GameUtils.formatTime(whiteTime), false);
        blackClockLabel = GameUtils.createTimeLabel(GameUtils.formatTime(blackTime), true);

        whiteTimeContainer = GameUtils.createTimeContainer(false, whiteClockLabel);
        blackTimeContainer = GameUtils.createTimeContainer(true, blackClockLabel);

        // Create draw/resign buttons
        Button whiteOfferDrawBtn = GameUtils.createIconButton("🤚", 60, 35);
        Button blackOfferDrawBtn = GameUtils.createIconButton("🤚", 60, 35);
        Button whiteResignBtn = GameUtils.createIconButton("🏁", 60, 35);
        Button blackResignBtn = GameUtils.createIconButton("🏁", 60, 35);

        // Create player panels with all components
        blackPanel = GameUtils.createPlayerPanel(
                "BLACK", true,
                blackPlayer.getUserName(), blackPlayer.getRating(),
                blackOfferDrawBtn, blackResignBtn, blackClockLabel, blackTimeContainer,
                () -> handleOfferDraw(true), () -> handleResign(true)
        );

        whitePanel = GameUtils.createPlayerPanel(
                "WHITE", false,
                whitePlayer.getUserName(), whitePlayer.getRating(),
                whiteOfferDrawBtn, whiteResignBtn, whiteClockLabel, whiteTimeContainer,
                () -> handleOfferDraw(false), () -> handleResign(false)
        );

        // ✅ EXTRACT AND ASSIGN the VBox references from the panels
        // The panels are built with structure: playerInfoLeft, spacer, offerDrawBox, resignBox, buttonSpacer, clockBox

        // Extract offer draw boxes (index 2)
        if (blackPanel != null && blackPanel.getChildren().size() > 2) {
            blackOfferDrawBox = (VBox) blackPanel.getChildren().get(2);
        }
        if (whitePanel != null && whitePanel.getChildren().size() > 2) {
            whiteOfferDrawBox = (VBox) whitePanel.getChildren().get(2);
        }

        // Extract resign boxes (index 3)
        if (blackPanel != null && blackPanel.getChildren().size() > 3) {
            blackResignBox = (VBox) blackPanel.getChildren().get(3);
        }
        if (whitePanel != null && whitePanel.getChildren().size() > 3) {
            whiteResignBox = (VBox) whitePanel.getChildren().get(3);
        }

        // Create all popups once (with listeners attached)
        createPopups();
    }

    private void createPopups() {
        // Create draw offer popups
        whiteDrawPopup = GameUtils.createDrawOfferPopup(
                false,
                () -> {
                    showResult(1, 25);
                },
                () -> {
                    if (whiteOfferDrawBox != null) whiteOfferDrawBox.setVisible(true);
                    if (whiteResignBox != null) whiteResignBox.setVisible(true);
                }
        );

        blackDrawPopup = GameUtils.createDrawOfferPopup(
                true,
                () -> {
                    showResult(1, 25);
                },
                () -> {
                    if (blackOfferDrawBox != null) blackOfferDrawBox.setVisible(true);
                    if (blackResignBox != null) blackResignBox.setVisible(true);
                }
        );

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

        mainLayout.setStyle("-fx-background-image: url('" + PreLoad.GAME_CONTROL_BG_IMG.getUrl() + "');" +
                "-fx-background-size: cover;" +
                "-fx-background-position: center;");

        VBox spacer = new VBox();
        spacer.setPrefHeight(10);

        mainLayout.getChildren().addAll(topPanel, spacer, blackPanel);

        HBox boardRow = new HBox();
        boardRow.setAlignment(Pos.CENTER);
        boardRow.setStyle("-fx-background-image: url('" + PreLoad.GAME_BOARD_BG_IMG.getUrl() + "');" +
                "-fx-background-size: cover;" +
                "-fx-background-position: center;");
        boardRow.getChildren().add(chessView);

        mainLayout.getChildren().addAll(boardRow, whitePanel);
    }

    // ==================== ACTION HANDLERS ====================

    private void handleUndo() {
        if (!moves.isEmpty()) {
            Move m = undoLastMove();
            if (m == null) {
                whiteTime = blackTime = minute * 60;
                updateClock(GameUtils.formatTime(whiteTime), true);
                updateClock(GameUtils.formatTime(blackTime), false);
            } else {
                whiteTime = m.whiteTimeStamp;
                blackTime = m.blackTimeStamp;
                updateClock(GameUtils.formatTime(whiteTime), true);
                updateClock(GameUtils.formatTime(blackTime), false);
            }
        }
    }

    private void handleOfferDraw(boolean isBlack) {
        if (isBlack) {
            // Black is offering draw - show popup for WHITE (forBlackPlayer = false)
            Bounds whiteBounds = whitePanel.localToScreen(whitePanel.getBoundsInLocal());
            showDrawOfferPopup(false, 358, whiteBounds.getMinY() + 15);  // White's corner (bottom)
            if (whiteResignBox != null) whiteResignBox.setVisible(false);  // Hide white's resign
            if (whiteOfferDrawBox != null) whiteOfferDrawBox.setVisible(false);  // Hide white's draw button
        } else {
            // White is offering draw - show popup for BLACK (forBlackPlayer = true)
            Bounds blackBounds = blackPanel.localToScreen(blackPanel.getBoundsInLocal());
            showDrawOfferPopup(true, 358, blackBounds.getMinY() + 15);
//            showDrawOfferPopup(true, 358, 121);   // Black's corner (top)
            if (blackResignBox != null) blackResignBox.setVisible(false);  // Hide black's resign
            if (blackOfferDrawBox != null) blackOfferDrawBox.setVisible(false);  // Hide black's draw button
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

                if (timePause) {
                    pauseBtn.setText("||");
                    timePause = false;  // Resume the timer
                }

                if (!gameStarted) {
                    timer.schedule(task, 0, 1);
                    gameStarted = true;
                }

                if (board.board[selectedFrom.x][selectedFrom.y] instanceof Pawn &&
                        (clickedBox.y == 0 || clickedBox.y == 7)) {
                    showPawnPromotion(selectedFrom, clickedBox);
                } else {
                    completeMove(selectedFrom, clickedBox);
                }
            }

            chessView.clearHighlights();
            selectedFrom = null;

        }
    }

    private void completeMove(Box from, Box to) {
        int win = board.move(from, to, moves, whiteTime, blackTime);

        if (pauseBtn.isDisabled()) {
            pauseBtn.setDisable(false);
            pauseBtn.setOpacity(1);
        }


        if(MainFX.isBoardFlip)
            flipBoard();
        else
            chessView.updateBoard();

        updateMoveHistory();

        setActivePlayer(currentSide == 2);
        showResult(currentSide, win);

        if (currentSide == 1) {
            whiteTime += increment;
            updateClock(GameUtils.formatTime(whiteTime), true);
        } else {
            blackTime += increment;
            updateClock(GameUtils.formatTime(blackTime), false);
        }

        checkFiftyMoveRule();

        currentSide = 3 - currentSide;

    }

    private void checkFiftyMoveRule() {
        if (board.draw50moveCounter >= 100 && !fiftyMovePopupActive) {
            showFiftyMoveDrawPopup();
            if (blackOfferDrawBox != null) blackOfferDrawBox.setVisible(false);
            if (whiteOfferDrawBox != null) whiteOfferDrawBox.setVisible(false);
            if (whiteResignBox != null) whiteResignBox.setVisible(false);
            if (blackResignBox != null) blackResignBox.setVisible(false);

            if (whiteDrawPopup != null && whiteDrawPopup.isShowing()) whiteDrawPopup.hide();
            else if (blackDrawPopup != null && blackDrawPopup.isShowing()) blackDrawPopup.hide();
        } else if (fiftyMovePopupActive && board.draw50moveCounter < 50) {
            closeFiftyMovePopups();
            if (blackOfferDrawBox != null) blackOfferDrawBox.setVisible(true);
            if (whiteOfferDrawBox != null) whiteOfferDrawBox.setVisible(true);
            if (whiteResignBox != null) whiteResignBox.setVisible(true);
            if (blackResignBox != null) blackResignBox.setVisible(true);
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
        board.move(selectedFrom, clickedBox, moves, whiteTime, blackTime);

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

        if (pauseBtn != null) pauseBtn.setVisible(true);


        if(MainFX.isBoardFlip)
            flipBoard();
        else
            chessView.updateBoard();

        updateMoveHistory();

        setActivePlayer(currentSide == 2);
        showResult(currentSide, win);

        if (currentSide == 1) {
            whiteTime += increment;
            updateClock(GameUtils.formatTime(whiteTime), true);
        } else {
            blackTime += increment;
            updateClock(GameUtils.formatTime(blackTime), false);
        }
        currentSide = 3 - currentSide;

    }

    private Move undoLastMove() {
        Move m = board.undoLastMove(moves);

        if(MainFX.isBoardFlip)
            flipBoard();
        else
            chessView.updateBoard();

        updateMoveHistory();
        selectedFrom = null;
        chessView.clearHighlights();

        checkFiftyMoveRule();

        setActivePlayer(currentSide == 2);
        currentSide = 3 - currentSide;

        return m;
    }

    // ==================== POPUP METHODS ====================

    private void showDrawOfferPopup(boolean forBlackPlayer, double x, double y) {
        Popup popup = forBlackPlayer ? blackDrawPopup : whiteDrawPopup;

        if (popup != null) {
            Window window = chessView.getScene().getWindow();

            // Add window listeners if not already added
            GameUtils.addPopupWindowListeners(popup, window, x, y);

            popup.show(window, window.getX() + x, window.getY() + y);
        }
    }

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
        updatePlayerStats(side, type);

        // Disable UI elements
        if (pauseBtn != null) {
            pauseBtn.setDisable(true);
            pauseBtn.setOpacity(0.5);
        }
        if (whiteResignBox != null) whiteResignBox.setVisible(false);
        if (blackResignBox != null) blackResignBox.setVisible(false);
        if (whiteOfferDrawBox != null) whiteOfferDrawBox.setVisible(false);
        if (blackOfferDrawBox != null) blackOfferDrawBox.setVisible(false);
        chessView.updateBoard();

        resetClockToDefaultState();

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

    private void updatePlayerStats(int side, int type) {
        if (type <= 13) {
            if (currentSide == 1) {
                whitePlayer.won(blackPlayer.getRating());
                blackPlayer.lost(whitePlayer.getRating());
            } else {
                whitePlayer.lost(blackPlayer.getRating());
                blackPlayer.won(whitePlayer.getRating());
            }
        } else {
            whitePlayer.drawn(blackPlayer.getRating());
            blackPlayer.drawn(whitePlayer.getRating());
        }

        // Sort players
        players.remove(whitePlayer);
        players.remove(blackPlayer);

        int id = 0;
        while (id < players.size() && players.get(id).getRating() > whitePlayer.getRating()) id++;
        players.add(id, whitePlayer);

        id = 0;
        while (id < players.size() && players.get(id).getRating() > blackPlayer.getRating()) id++;
        players.add(id, blackPlayer);

        Player.updateFile(players);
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

    private void updateClock(String time, boolean isWhite) {
        if (isWhite && whiteClockLabel != null) {
            whiteClockLabel.setText(time);
        } else if (!isWhite && blackClockLabel != null) {
            blackClockLabel.setText(time);
        }
    }

    public void setActivePlayer(boolean isWhiteActive) {
        // Reset both to inactive
        if (whiteTimeContainer != null) {
            whiteTimeContainer.setStyle(
                    "-fx-background-color: #ecf0f1;" +
                            "-fx-background-radius: 5;" +
                            "-fx-border-color: #bdc3c7;" +
                            "-fx-border-width: 1;" +
                            "-fx-border-radius: 5;"
            );
        }
        if (whiteClockLabel != null) {
            whiteClockLabel.setStyle(
                    "-fx-font-size: 17;" +
                            "-fx-font-weight: bold;" +
                            "-fx-font-family: 'Monospaced';" +
                            "-fx-text-fill: #27ae60;"
            );
        }

        if (blackTimeContainer != null) {
            blackTimeContainer.setStyle(
                    "-fx-background-color: #34495e;" +
                            "-fx-background-radius: 5;" +
                            "-fx-border-color: #7f8c8d;" +
                            "-fx-border-width: 1;" +
                            "-fx-border-radius: 5;"
            );
        }
        if (blackClockLabel != null) {
            blackClockLabel.setStyle(
                    "-fx-font-size: 17;" +
                            "-fx-font-weight: bold;" +
                            "-fx-font-family: 'Monospaced';" +
                            "-fx-text-fill: #27ae60;"
            );
        }

        // Highlight active player
        if (isWhiteActive && whiteTimeContainer != null) {
            whiteTimeContainer.setStyle(
                    "-fx-background-color: #277aae;" +
                            "-fx-background-radius: 5;" +
                            "-fx-border-color: #ffffff;" +
                            "-fx-border-width: 2;" +
                            "-fx-border-radius: 5;"
            );
            if (whiteClockLabel != null) {
                whiteClockLabel.setStyle(
                        "-fx-font-size: 18;" +
                                "-fx-font-weight: bold;" +
                                "-fx-font-family: 'Monospaced';" +
                                "-fx-text-fill: #FFFFFF;"
                );
            }
        } else if (!isWhiteActive && blackTimeContainer != null) {
            blackTimeContainer.setStyle(
                    "-fx-background-color: #277aae;" +
                            "-fx-background-radius: 5;" +
                            "-fx-border-color: #2c3e50;" +
                            "-fx-border-width: 2;" +
                            "-fx-border-radius: 5;"
            );
            if (blackClockLabel != null) {
                blackClockLabel.setStyle(
                        "-fx-font-size: 18;" +
                                "-fx-font-weight: bold;" +
                                "-fx-font-family: 'Monospaced';" +
                                "-fx-text-fill: #FFFFFF;"
                );
            }
        }
    }

    public void resetClockToDefaultState() {
        if (whiteTimeContainer != null) {
            whiteTimeContainer.setStyle(
                    "-fx-background-color: #ecf0f1;" +
                            "-fx-background-radius: 5;" +
                            "-fx-border-color: #bdc3c7;" +
                            "-fx-border-width: 1;" +
                            "-fx-border-radius: 5;"
            );
        }
        if (whiteClockLabel != null) {
            whiteClockLabel.setStyle(
                    "-fx-font-size: 16;" +
                            "-fx-font-weight: bold;" +
                            "-fx-font-family: 'Monospaced';" +
                            "-fx-text-fill: #7f8c8d;"
            );
        }

        if (blackTimeContainer != null) {
            blackTimeContainer.setStyle(
                    "-fx-background-color: #34495e;" +
                            "-fx-background-radius: 5;" +
                            "-fx-border-color: #7f8c8d;" +
                            "-fx-border-width: 1;" +
                            "-fx-border-radius: 5;"
            );
        }
        if (blackClockLabel != null) {
            blackClockLabel.setStyle(
                    "-fx-font-size: 16;" +
                            "-fx-font-weight: bold;" +
                            "-fx-font-family: 'Monospaced';" +
                            "-fx-text-fill: #95a5a6;"
            );
        }
    }


    private boolean blackPanelOnTop = true;

    public void flipBoard() {
            chessView.flipBoard(currentSide == 2);

            var children = mainLayout.getChildren();
            // indices: 0=topPanel, 1=spacer, 2=playerPanelA, 3=boardRow, 4=playerPanelB

            var panelA = children.get(2);
            var panelB = children.get(4);

            children.remove(4);  // remove higher index first to avoid index shift
            children.remove(2);

            children.add(2, panelB);  // put what was bottom → top
            children.add(4, panelA);  // put what was top → bottom}

            blackPanelOnTop = ! blackPanelOnTop;
//        }
    }

    private void showIngameSettings() {

        settingsOpen = true;
        // ── Settings card ─────────────────────────────────────────────────
        VBox card = MenuUtils.createSettingsContainer();
        Label title = MenuUtils.createSettingsTitle();

        // ── Close button (top right) ──────────────────────────────────────
        Button closeBtn = new Button("✕");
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
        Button soundOn  = MenuUtils.createSettingYesButton(MainFX.soundEnabled);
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
        Button flipOn  = MenuUtils.createSettingYesButton(MainFX.isBoardFlip);
        Button flipOff = MenuUtils.createSettingNoButton(!MainFX.isBoardFlip);
        flipOn.setOnAction(e -> {
            MainFX.isBoardFlip = true;

            if(currentSide == 2 && blackPanelOnTop) {
                flipBoard();
                chessView.flipBoard(currentSide == 1);
            }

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
        Button hlOn  = MenuUtils.createSettingYesButton(MainFX.highlightLastMove);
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
            popup.hide();
            settingsOpen = false;
        });

        Window window = mainLayout.getScene().getWindow();

        popup.setOnShown(e -> {
            // center on window
            popup.setX(window.getX() + (window.getWidth()  - popup.getWidth())  / 2);
            popup.setY(window.getY() + (window.getHeight() - popup.getHeight()) / 2 + 50);

            // block board clicks while open
            chessView.setBoardDisabled(true);

            // follow window move/minimize
            GameUtils.addPopupWindowListeners(
                    popup, window,
                    (window.getWidth()  - popup.getWidth())  / 2,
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
