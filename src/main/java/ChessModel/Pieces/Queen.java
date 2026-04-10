package ChessModel.Pieces;

import ChessModel.*;

import java.io.Serializable;
import java.util.ArrayList;

public class Queen extends Piece implements Serializable {

    public Queen(int SIDE) {
        super(SIDE);
        NAME = 'Q';
        VALUE = 9;
    }

    @Override
    public ArrayList<Box> pseudoLegalMoves(int x, int y, int SIDE, Board board1) {


        Bishop fakeBishop = new Bishop(SIDE);
        ArrayList<Box> li = new ArrayList<>(fakeBishop.pseudoLegalMoves(x, y, SIDE, board1));
        Rook fakeRook = new Rook(SIDE);
        li.addAll(fakeRook.pseudoLegalMoves(x, y, SIDE, board1));

        return li;
    }
}

