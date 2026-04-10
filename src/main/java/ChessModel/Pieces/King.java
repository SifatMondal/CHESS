package ChessModel.Pieces;

import ChessModel.*;

import java.io.Serializable;
import java.util.ArrayList;


public class King extends Piece implements Serializable {

    public int x, y;
    public Move castleLostAt = null;

    public King(int SIDE) {
        super(SIDE);
        NAME = 'K';
    }

    private final int[] ARR = new int[]{0, +1, -1};

    public ArrayList<Box> pseudoLegalMoves(int x, int y, int SIDE, Board board1) {
        ArrayList<Box> li = new ArrayList<>();

        for (int dx : ARR) {
            for (int dy : ARR) {
                if (dx == 0 && dy == 0) continue;
                int nx = x + dx, ny = y + dy;
                if (checkBound(nx, ny) && board1.checkBlockade(nx, ny, SIDE) != 1)
                    li.add(new Box(nx, ny));
            }
        }

        if(castleLostAt == null){
            if(checkBound(x+3,y)) {
                if (board1.board[x + 3][y] instanceof Rook && ((Rook) board1.board[x + 3][y]).castleLostAt == null) {
                    if (board1.board[x + 1][y] == null && board1.board[x + 2][y] == null) {
                        li.add(new Box(x + 2, y));
                        li.add(new Box(x+3, y));
                    }
                }
            }
            if(checkBound(x-4, y)) {
                if (board1.board[x - 4][y] instanceof Rook && ((Rook) board1.board[x - 4][y]).castleLostAt == null) {
                    if (board1.board[x - 1][y] == null && board1.board[x - 2][y] == null && board1.board[x - 3][y] == null) {
                        li.add(new Box(x - 2, y));
                        li.add(new Box(x-4, y));
                    }
                }
            }
        }

        return li;
    }
}
