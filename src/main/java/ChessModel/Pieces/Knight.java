package ChessModel.Pieces;

import ChessModel.*;

import java.io.Serializable;
import java.util.ArrayList;

public class Knight extends Piece implements Serializable {

    public Knight(int SIDE) {
        super(SIDE);
        NAME = 'N';
        VALUE = 3;
    }

//    UNCLEAN CODE : (bt more efficient)
    @Override
    public ArrayList<Box> pseudoLegalMoves(int x, int y, int SIDE, Board board1) {
        ArrayList<Box> li = new ArrayList<>();

        if (checkBound(x + 2, y + 1) && board1.checkBlockade(x + 2, y + 1, SIDE) != 1)
            li.add(new Box(x + 2, y + 1));

        if (checkBound(x + 2, y - 1) && board1.checkBlockade(x + 2, y - 1, SIDE) != 1)
            li.add(new Box(x + 2, y - 1));

        if (checkBound(x - 2, y + 1) && board1.checkBlockade(x - 2, y + 1, SIDE) != 1)
            li.add(new Box(x - 2, y + 1));

        if (checkBound(x - 2, y - 1) && board1.checkBlockade(x - 2, y - 1, SIDE) != 1)
            li.add(new Box(x - 2, y - 1));

        if (checkBound(x + 1, y + 2) && board1.checkBlockade(x + 1, y + 2, SIDE) != 1)
            li.add(new Box(x + 1, y + 2));

        if (checkBound(x + 1, y - 2) && board1.checkBlockade(x + 1, y - 2, SIDE) != 1)
            li.add(new Box(x + 1, y - 2));

        if (checkBound(x - 1, y + 2) && board1.checkBlockade(x - 1, y + 2, SIDE) != 1)
            li.add(new Box(x - 1, y + 2));

        if (checkBound(x - 1, y - 2) && board1.checkBlockade(x - 1, y - 2, SIDE) != 1)
            li.add(new Box(x - 1, y - 2));


        return li;
    }
}
