package ChessModel.Pieces;

import ChessModel.*;

import java.io.Serializable;
import java.util.ArrayList;

public class Rook extends Piece implements Serializable {
    public Move castleLostAt = null;

    public Rook(int SIDE){
        super(SIDE);
        NAME = 'R';
        VALUE = 5;
    }

//    UNCLEAN CODE : (bt more efficient)
    @Override
    public ArrayList<Box> pseudoLegalMoves(int x, int y, int SIDE, Board board1){
        ArrayList<Box> li = new ArrayList<>();
        for(int i = x+1; i<8; i++){
            if (board1.checkBlockade(i, y, SIDE) == 1)
                break;
            else if (board1.checkBlockade(i, y, SIDE) == -1){
                li.add(new Box(i, y));
            break;
            }
            li.add(new Box(i, y));
        }
        for(int i = x-1; i>=0; i--) {
            if (board1.checkBlockade(i, y, SIDE) == 1)
                break;
            else if (board1.checkBlockade(i, y, SIDE) == -1) {
                li.add(new Box(i, y));
                break;
            }
            li.add(new Box(i, y));
        }
        for(int i = y+1; i<8; i++){
            if (board1.checkBlockade(x, i, SIDE) == 1)
                break;
            else if (board1.checkBlockade(x, i, SIDE) == -1){
                li.add(new Box(x, i));
                break;
            }
            li.add(new Box(x, i));
        }
        for(int i = y-1; i>=0; i--){
            if (board1.checkBlockade(x, i, SIDE) == 1)
                break;
            else if (board1.checkBlockade(x, i, SIDE) == -1){
                li.add(new Box(x, i));
                break;
            }
            li.add(new Box(x, i));
        }
        return li;
    }
}
