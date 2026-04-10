package ChessModel;

import ChessModel.Pieces.*;

import java.io.Serializable;

public class Move implements Serializable {
    public final Box from, to;
    public final Piece movedPiece;
    public final Piece takenPiece;
    public char checkStatus;
    public char pawnPromotion;
    public double whiteTimeStamp, blackTimeStamp;
    public int draw50moveCounterStamp;
    public String currBoardFEN;

    public Move(Box from, Box to, Piece movedPiece, Piece takenPiece, char checkStatus, double whiteTimeStamp,
                double blackTimeStamp, int draw50moveCounterStamp, String currBoardFEN) {
        this.from = from;
        this.to = to;
        this.movedPiece = movedPiece;
        this.takenPiece = takenPiece;
        this.checkStatus = checkStatus;
        this.whiteTimeStamp = whiteTimeStamp;
        this.blackTimeStamp = blackTimeStamp;
        this.draw50moveCounterStamp = draw50moveCounterStamp;
        this.currBoardFEN = currBoardFEN;
    }

    // for Computer
    public Move(Box from, Box to, Piece movedPiece, Piece takenPiece, char checkStatus, int draw50moveCounterStamp, String currBoardFEN) {
        this.from = from;
        this.to = to;
        this.movedPiece = movedPiece;
        this.takenPiece = takenPiece;
        this.checkStatus = checkStatus;
        this.draw50moveCounterStamp = draw50moveCounterStamp;
        this.currBoardFEN = currBoardFEN;
    }

    @Override
    public String toString() {
        if (movedPiece instanceof King && Math.abs(to.x - from.x) == 2) {
            if (to.x == 6) return "O-O";
            else return "O-O-O";
        }

        StringBuilder temp = new StringBuilder();
        temp.append(movedPiece.getName()).append(" ").append(from);
        if (takenPiece != null) temp.append("x");
        temp.append(to);
        if (pawnPromotion != '\0') temp.append('=').append(pawnPromotion);
        temp.append(checkStatus).append(" ");
        return temp.toString();
    }


    private String square(Box b) {
        char file = (char) ('a' + b.x);
        char rank = (char) ('1' + b.y);
        return "" + file + rank;
    }


    public String moveToString() {
        StringBuilder s = new StringBuilder();

        // normal move
        s.append(square(from));
        s.append(square(to));

        // promotion detection
        if (movedPiece instanceof Pawn) {
            if (to.y == 7 || to.y == 0) {
                // Stockfish assumes promotion piece appended.
                // If you don't store promotion piece yet,
                // ALWAYS send queen (most engines do this).
                s.append('q');
            }
        }

        return s.toString();
    }
}
