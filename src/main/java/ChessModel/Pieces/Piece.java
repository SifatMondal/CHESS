package ChessModel.Pieces;

import ChessModel.*;

import java.io.Serializable;
import java.util.ArrayList;

public abstract class Piece implements Serializable {
    public final int SIDE;
    protected int VALUE;
    protected char NAME;


    protected Piece(int SIDE) {
        this.SIDE = SIDE;
    }

    public int getValue() {
        return VALUE;
    }

    public char getName() {
        return NAME;
    }

    protected boolean checkBound(int x, int y) {
        return x >= 0 && x <= 7 && y >= 0 && y <= 7;
    }

    public abstract ArrayList<Box> pseudoLegalMoves(int x, int y, int SIDE, Board board1);
}
