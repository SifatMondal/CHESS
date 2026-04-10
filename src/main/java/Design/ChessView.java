package Design;

import ChessModel.*;
import ChessModel.Pieces.*;

import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.text.FontWeight;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.scene.text.Font;
import javafx.scene.paint.Color;
import javafx.geometry.Pos;
import javafx.geometry.Insets;

import java.util.ArrayList;

/**
 * Chess board view with customizable colors.
 * This class handles ONLY the visual representation of the chess board.
 */
public class ChessView extends GridPane {

    private static final int TILE_SIZE = 72;
    private Board board;
    private OnSquareClickedListener clickListener;
    private ArrayList<StackPane> squares = new ArrayList<>();

    // Theme colors
    private Color lightSquareColor;
    private Color darkSquareColor;
    private Color whitePieceColor;
    private Color blackPieceColor;

    // Coordinate labels
    private String[] files = {"a", "b", "c", "d", "e", "f", "g", "h"};
    private String[] ranks = {"1", "2", "3", "4", "5", "6", "7", "8"};

    public interface OnSquareClickedListener {
        void onClick(int x, int y);
    }


    /**
     * Constructor with customizable colors
     */
    public ChessView(Board board,
                     Color lightSquareColor,
                     Color darkSquareColor,
                     Color whitePieceColor,
                     Color blackPieceColor,
                     boolean isWhite) {
        this.board = board;
        this.lightSquareColor = lightSquareColor;
        this.darkSquareColor = darkSquareColor;
        this.whitePieceColor = whitePieceColor;
        this.blackPieceColor = blackPieceColor;

        setHgap(0);
        setVgap(0);
        createBoard(isWhite);
        addCoordinates(isWhite);
    }

    public void setOnSquareClicked(OnSquareClickedListener listener) {
        this.clickListener = listener;
    }

    /**
     * Update the entire board with current piece positions
     */
    public void updateBoard() {
        // Remove all pieces and highlights (keep only background and coordinates)
        for (StackPane square : squares) {
            square.getChildren().removeIf(node ->
                    node instanceof Text &&
                            !((Text) node).getText().matches("[a-h1-8]") ||
                            node instanceof Rectangle && node != square.getChildren().getFirst()
            );
        }

//         Add pieces
        for (int y = 7; y >= 0; y--) {
            for (int x = 0; x < 8; x++) {
                Piece piece = board.board[x][y];
                if (piece != null) {
                    addPiece(x, y, piece);
                }
            }
        }

    }

    /**
     * Update theme colors
     */
    public void updateTheme(Color lightSquareColor, Color darkSquareColor,
                            Color whitePieceColor, Color blackPieceColor, boolean isWhite) {
        this.lightSquareColor = lightSquareColor;
        this.darkSquareColor = darkSquareColor;
        this.whitePieceColor = whitePieceColor;
        this.blackPieceColor = blackPieceColor;

        // Redraw board with new colors
        recreateBoard(isWhite);
    }

    /**
     * Show board with legal moves highlighted
     */
    public void showBoardWithLegalMoves(ArrayList<Box> legalMoves) {
        // First, update the board normally
        updateBoard();

        // Then highlight legal moves
        for (Box move : legalMoves) {
            highlightAsLegalMove(move.x, move.y);
        }
    }


    /**
     * Highlight a specific square (for selected piece)
     */
    public void highlightSquare(int x, int y, Color color) {
        StackPane square = getSquare(x, y);

        Rectangle highlight = new Rectangle(TILE_SIZE, TILE_SIZE);
        highlight.setFill(Color.rgb(66, 133, 244, 0.4)); // Chess.com blue

        // Add highlight at index 1 (right after background, before piece)
        square.getChildren().add(1, highlight);
    }

    /**
     * Highlight a legal move square (with board-aware colors)
     */
    public void highlightAsLegalMove(int x, int y) {
        StackPane square = getSquare(x, y);

        Rectangle highlight = new Rectangle(TILE_SIZE, TILE_SIZE);

        // Check if square is light or dark
        if ((x + y) % 2 == 0) {
            // Light square - deeper beige/brown
            highlight.setFill(Color.rgb(210, 180, 140, 0.6)); // Darker beige
        } else {
            // Dark square - deeper brown
            highlight.setFill(Color.rgb(139, 69, 19, 0.6)); // Darker brown
        }

        // Add highlight at index 1 (right after background, before piece)
        square.getChildren().add(1, highlight);
    }

    /**
     * Clear all highlights
     */
    public void clearHighlights() {
        for (StackPane square : squares) {
            square.getChildren().removeIf(node ->
                    node instanceof Rectangle && node != square.getChildren().getFirst()
            );
        }
    }

    /**
     * Enable/disable board interaction
     */
    public void setBoardDisabled(boolean disabled) {
        this.setDisable(disabled);
        this.setMouseTransparent(disabled);
        if (disabled) {
            this.setStyle(this.getStyle() + "-fx-opacity: 0.95;");
        } else {
            this.setStyle(this.getStyle().replace("-fx-opacity: 0.95;", ""));
        }
    }

    // ==================== PRIVATE HELPER METHODS ====================

    private void createBoard(boolean isWhite) {
        squares.clear();
        getChildren().clear();

        // Create 8x8 grid
        if(isWhite) {
            for (int y = 7; y >= 0; y--) {
                for (int x = 0; x < 8; x++) {
                    StackPane square = createSquare(x, y);
                    add(square, x, 7 - y);
                    squares.add(square);
                }
            }
        }else {
            for (int y = 7; y >= 0; y--) {
                for (int x = 0; x < 8; x++) {
                    StackPane square = createSquare(x, y);
                    add(square, 7 - x, y);
                    squares.add(square);
                }
            }
        }


    }

    private void recreateBoard(boolean isWhite) {
        squares.clear();
//        getChildren().clear();
        createBoard(isWhite);
        addCoordinates(isWhite);
        updateBoard();
    }

    private StackPane createSquare(int x, int y) {
        StackPane square = new StackPane();
        square.setPrefSize(TILE_SIZE, TILE_SIZE);

        // Background color using theme colors
        Rectangle bg = new Rectangle(TILE_SIZE, TILE_SIZE);
        if ((x + y) % 2 == 0) {
            bg.setFill(lightSquareColor);
        } else {
            bg.setFill(darkSquareColor);
        }
        square.getChildren().add(bg);

        // Click handler
        int finalX = x;
        int finalY = y;
        square.setOnMouseClicked(e -> {
            if (clickListener != null) {
                clickListener.onClick(finalX, finalY);
            }
        });

        return square;
    }

    private void addCoordinates(boolean isWhite) {
        // Add file labels (a-h) at bottom
        if(isWhite) {
            for (int x = 0; x < 8; x++) {
                Text label = new Text(files[x]);
                label.setFont(Font.font(12));
                label.setFill(Color.BLACK);

                StackPane square = (StackPane) getChildren().get(7 * 8 + x);
                StackPane.setAlignment(label, Pos.BOTTOM_RIGHT);
                StackPane.setMargin(label, new Insets(0, 5, 5, 0));
                square.getChildren().add(label);
            }

            // Add rank labels (1-8) on left
            for (int y = 0; y < 8; y++) {
                Text label = new Text(ranks[7 - y]);
                label.setFont(Font.font(12));
                label.setFill(Color.BLACK);

                StackPane square = (StackPane) getChildren().get(y * 8);
                StackPane.setAlignment(label, Pos.TOP_LEFT);
                StackPane.setMargin(label, new Insets(5, 0, 0, 5));
                square.getChildren().add(label);
            }
        }
        else{
            for (int x = 0; x < 8; x++) {
                Text label = new Text(files[x]);
                label.setFont(Font.font(12));
                label.setFill(Color.BLACK);

                StackPane square = (StackPane) getChildren().get( x);
                StackPane.setAlignment(label, Pos.BOTTOM_LEFT);
                StackPane.setMargin(label, new Insets(0, 5, 5, 5));
                square.getChildren().add(label);
            }

            // Add rank labels (1-8) on right
            for (int y = 7; y >= 0; y--) {
                Text label = new Text(ranks[7 - y]);
                label.setFont(Font.font(12));
                label.setFill(Color.BLACK);

                StackPane square = (StackPane) getChildren().get(y * 8 );
                StackPane.setAlignment(label, Pos.TOP_RIGHT);
                StackPane.setMargin(label, new Insets(5, 5, 0, 0));
                square.getChildren().add(label);
            }
        }
    }

    private void addPiece(int x, int y, Piece piece) {
        StackPane square = getSquare(x, y);

        String pieceText = getPieceString(piece);
        Text text = new Text(pieceText);

        if (piece.SIDE == 1) { // White
            text.setFont(Font.font("Arial", FontWeight.NORMAL, 36));
            text.setFill(whitePieceColor);
            text.setStroke(Color.BLACK);
            text.setStrokeWidth(1);
        } else { // Black
            text.setFont(Font.font("Arial", FontWeight.NORMAL, 36));
            text.setFill(blackPieceColor);
            text.setStroke(Color.BLACK);
            text.setStrokeWidth(2);
        }

        square.getChildren().add(text);
    }

    private String getPieceString(Piece piece) {
        if (piece instanceof Pawn) {
            return piece.SIDE == 1 ? "♙" : "♟";
        } else if (piece instanceof Rook) {
            return piece.SIDE == 1 ? "♖" : "♜";
        } else if (piece instanceof Knight) {
            return piece.SIDE == 1 ? "♘" : "♞";
        } else if (piece instanceof Bishop) {
            return piece.SIDE == 1 ? "♗" : "♝";
        } else if (piece instanceof King) {
            return piece.SIDE == 1 ? "♔" : "♚";
        } else if (piece instanceof Queen) {
            return piece.SIDE == 1 ? "♕" : "♛";
        }
        return "?";
    }

    private StackPane getSquare(int x, int y) {
        int index = (7 - y) * 8 + x;
        return (StackPane) getChildren().get(index);
    }

    public void flipBoard(boolean isWhite){
        recreateBoard(isWhite);
    }

    // ==================== GETTERS ====================

    public int getTileSize() {
        return TILE_SIZE;
    }
}