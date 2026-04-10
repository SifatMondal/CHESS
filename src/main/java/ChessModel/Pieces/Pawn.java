package ChessModel.Pieces;

import ChessModel.*;

import java.io.Serializable;
import java.util.ArrayList;

public class Pawn extends Piece implements Serializable {


    public Pawn(int SIDE) {
        super(SIDE);
        NAME = ' ';
        VALUE = 1;
    }

//    UNCLEAN CODE : (bt more efficient)
    @Override
    public ArrayList<Box> pseudoLegalMoves(int x, int y, int side, Board board1) {
        ArrayList<Box> li = new ArrayList<>();
        if (side == 1 && y == 1) {
            if (board1.checkBlockade(x, 2, SIDE) == 0) {
                ;
                li.add(new Box(x, 2));
                if (board1.checkBlockade(x, 3, SIDE) == 0) li.add(new Box(x, 3));
            }
            if (x < 7 && board1.checkBlockade(x + 1, y + 1, SIDE) == -1) li.add(new Box(x + 1, y + 1));
            if (x > 0 && board1.checkBlockade(x - 1, y + 1, SIDE) == -1) li.add(new Box(x - 1, y + 1));
        } else if (side == 2 && y == 6) {
            if (board1.checkBlockade(x, 5, SIDE) == 0) {
                li.add(new Box(x, 5));
                if (board1.checkBlockade(x, 4, SIDE) == 0) li.add(new Box(x, 4));
            }
            if (x < 7 && board1.checkBlockade(x + 1, y - 1, SIDE) == -1) li.add(new Box(x + 1, y - 1));
            if (x > 0 && board1.checkBlockade(x - 1, y - 1, SIDE) == -1) li.add(new Box(x - 1, y - 1));
        } else if (side == 1) {
            if (y < 7) {
                if (board1.checkBlockade(x, y + 1, SIDE) == 0) li.add(new Box(x, y + 1));
                if (x < 7 && board1.checkBlockade(x + 1, y + 1, SIDE) == -1) li.add(new Box(x + 1, y + 1));
                if (x > 0 && board1.checkBlockade(x - 1, y + 1, SIDE) == -1) li.add(new Box(x - 1, y + 1));
            }
        } else if (side == 2) {
            if (y > 0) {
                if (board1.checkBlockade(x, y - 1, SIDE) == 0) li.add(new Box(x, y - 1));
                if (x < 7 && board1.checkBlockade(x + 1, y - 1, SIDE) == -1) li.add(new Box(x + 1, y - 1));
                if (x > 0 && board1.checkBlockade(x - 1, y - 1, SIDE) == -1) li.add(new Box(x - 1, y - 1));
            }
        }

        return li;
    }

}
