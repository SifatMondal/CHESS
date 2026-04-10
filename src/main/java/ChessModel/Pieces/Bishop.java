package ChessModel.Pieces;

import ChessModel.*;

import java.io.Serializable;
import java.util.ArrayList;

public class Bishop extends Piece implements Serializable {

    public Bishop(int SIDE) {
        super(SIDE);
        NAME = 'B';
        VALUE = 3;
    }
    private final int[] ARR = new int[]{+1, -1};

    @Override
    public ArrayList<Box> pseudoLegalMoves(int x, int y, int SIDE, Board board1) {
        ArrayList<Box> li = new ArrayList<>();

        for (int dx : ARR) {
            for (int dy : ARR) {
                int xtemp = x + dx, ytemp = y + dy;
                while (checkBound(xtemp, ytemp)) {
                    if (board1.checkBlockade(xtemp, ytemp, SIDE) == 1)
                        break;
                    else if (board1.checkBlockade(xtemp, ytemp, SIDE) == -1) {
                        li.add(new Box(xtemp, ytemp));
                        break;
                    }
                    li.add(new Box(xtemp, ytemp));
                    xtemp += dx;
                    ytemp += dy;
                }
            }
        }

        return li;
    }
}
