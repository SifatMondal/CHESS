package ChessModel;

import ChessModel.Pieces.*;

import java.io.Serializable;
import java.util.ArrayList;

public class Board implements Serializable {
    public Piece[][] board = new Piece[8][8];

    public int whiteValue = 39;
    public int blackValue = 39;
    public int draw50moveCounter = 0; // 50 pair = 100 moves

    public King wKing = new King(1);
    public King bKing = new King(2);
    ArrayList<Box> checkGivingBoxes = new ArrayList<>();

    Piece[] tempPieces = new Piece[2];
    boolean tempPeriod = false;

    Move lastMove; // to track En-passant


    public Board() {
        setBoard();
    }

    public void setBoard() {
        for (int i = 0; i < 8; i++)
            board[i][1] = new Pawn(1);
        for (int i = 0; i < 8; i++)
            board[i][6] = new Pawn(2);

        board[0][0] = new Rook(1);
        board[7][0] = new Rook(1);
        board[1][0] = new Knight(1);
        board[6][0] = new Knight(1);
        board[2][0] = new Bishop(1);
        board[5][0] = new Bishop(1);

        board[0][7] = new Rook(2);
        board[7][7] = new Rook(2);
        board[1][7] = new Knight(2);
        board[6][7] = new Knight(2);
        board[2][7] = new Bishop(2);
        board[5][7] = new Bishop(2);

        board[3][0] = new Queen(1);
        board[wKing.x = 4][wKing.y = 0] = wKing;
        board[3][7] = new Queen(2);
        board[bKing.x = 4][bKing.y = 7] = bKing;
    }

    public String getCurrBoardFEN(boolean isWhite, ArrayList<Move> moves){
        StringBuilder fen = new StringBuilder();

        // First Field
        int blankCount = 0;

        for (int i = 7; i >= 0; i--) { // y-cord
            for (int j = 0; j < 8; j++) { // x-cord
                Piece cur = board[j][i];

                if (cur == null) {
                    blankCount++;
                    continue;
                }

                if (blankCount > 0) {
                    fen.append(blankCount);
                    blankCount = 0;
                }

                if (cur instanceof Pawn) {
                    if (cur.SIDE == 1) fen.append('P');
                    else fen.append('p');
                } else {
                    if (cur.SIDE == 1) fen.append(cur.getName());
                    else fen.append(Character.toLowerCase(cur.getName()));
                }

            }

            if (blankCount > 0) {
                fen.append(blankCount);
                blankCount = 0;
            }

            if (i != 0) fen.append("/");
        }

        // Second Field
        if (isWhite) fen.append(" w ");
        else fen.append(" b ");

        // Third Field
        String temp = "";
        if (wKing.castleLostAt == null) {
            if (board[7][0] instanceof Rook && ((Rook) board[7][0]).castleLostAt == null)
                temp += 'K';
            if (board[0][0] instanceof Rook && ((Rook) board[0][0]).castleLostAt == null)
                temp += 'Q';
        }
        if (bKing.castleLostAt == null) {
            if (board[7][7] instanceof Rook && ((Rook) board[7][7]).castleLostAt == null)
                temp += 'k';
            if (board[0][7] instanceof Rook && ((Rook) board[0][7]).castleLostAt == null)
                temp += 'q';
        }

        if (temp.isEmpty()) fen.append("- ");
        else fen.append(temp).append(' ');

        // Fourth field
        if (moves.isEmpty()) {
            fen.append("- ");
        } else {
            Move last = moves.getLast();
            if (last.movedPiece instanceof Pawn && Math.abs(last.from.y - last.to.y) == 2)
                fen.append(new Box(last.to.x, (last.to.y + last.from.y) / 2)).append(' ');
            else
                fen.append("- ");
        }

        return fen.toString();
    }

    public String getFEN(boolean isWhite, ArrayList<Move> moves) {
        return getCurrBoardFEN(isWhite, moves) +
                // Fifth Field
                draw50moveCounter / 2 + " " +
                // Sixth Field
                (moves.size() / 2 + 1);
    }


    public int move(Box from, Box to, ArrayList<Move> moves, double whiteTimeStamp, double blackTimeStamp) {
        Piece movingPiece = board[from.x][from.y];
        Piece takenPiece = board[to.x][to.y];

        if(movingPiece instanceof King && Math.abs(to.x - from.x) > 2){
            if(to.x == 7)
                to = new Box(from.x + 2, to.y);
            else if(to.x == 0)
            to = new Box(from.x - 2, to.y);
        }

        Move currmove = new Move(from, to, movingPiece, board[to.x][to.y], '\0', whiteTimeStamp, blackTimeStamp, 0, null);
        if (movingPiece instanceof King) {
            ((King) movingPiece).x = to.x;
            ((King) movingPiece).y = to.y;

            if (((King) movingPiece).castleLostAt == null) {
                ((King) movingPiece).castleLostAt = currmove;
                // check if it is castleMove
                if (Math.abs(to.x - from.x) == 2) {
                    if (to.x > 3) {
                        ((Rook) board[7][to.y]).castleLostAt = currmove;
                        board[5][to.y] = board[7][to.y];
                        board[7][to.y] = null;
                    } else {
                        ((Rook) board[0][to.y]).castleLostAt = currmove;
                        board[3][to.y] = board[0][to.y];
                        board[0][to.y] = null;
                    }
                }
            }
        } else if (movingPiece instanceof Rook) {
            ((Rook) movingPiece).castleLostAt = currmove;
        } else if (movingPiece instanceof Pawn) {
            if (takenPiece == null && to.x != from.x) { // en-passant checking
                board[to.x][from.y] = null; // capture the pawn
                if (movingPiece.SIDE == 1) blackValue -= 1;
                else whiteValue += 1;
            }
        }

        if (takenPiece != null) {
            if (takenPiece.SIDE == 1) whiteValue -= takenPiece.getValue();
            else blackValue -= takenPiece.getValue();
        }

        if (movingPiece instanceof Pawn || takenPiece != null) draw50moveCounter = 0;
        else draw50moveCounter++;
        currmove.draw50moveCounterStamp = draw50moveCounter;

        board[to.x][to.y] = movingPiece;
        board[from.x][from.y] = null;

        checkGivingBoxes.clear();

        kingCheckByPiece(to, movingPiece.SIDE);
        kingCheckbyOthers(from, movingPiece.SIDE);

        int win = checkWin(movingPiece.SIDE, moves);

        if (win == 11) currmove.checkStatus = '#';
        else if (!checkGivingBoxes.isEmpty()) currmove.checkStatus = '+';

        currmove.currBoardFEN = getCurrBoardFEN(movingPiece.SIDE == 2, moves);

        moves.add(currmove);
        lastMove = currmove;

        return win;
    }

    // for Computer Game
    public int move(Box from, Box to, ArrayList<Move> moves) {
        Piece movingPiece = board[from.x][from.y];
        Piece takenPiece = board[to.x][to.y];

        if(movingPiece instanceof King && Math.abs(to.x - from.x) > 2){
            if(to.x == 7)
                to = new Box(from.x + 2, to.y);
            else if(to.x == 0)
                to = new Box(from.x - 2, to.y);
        }

        Move currmove = new Move(from, to, movingPiece, board[to.x][to.y], '\0', 0, null);
        if (movingPiece instanceof King) {
            ((King) movingPiece).x = to.x;
            ((King) movingPiece).y = to.y;

            if (((King) movingPiece).castleLostAt == null) {
                ((King) movingPiece).castleLostAt = currmove;
                // check if it is castleMove
                if (Math.abs(to.x - from.x) == 2) {
                    if (to.x > 3) {
                        ((Rook) board[7][to.y]).castleLostAt = currmove;
                        board[5][to.y] = board[7][to.y];
                        board[7][to.y] = null;
                    } else {
                        ((Rook) board[0][to.y]).castleLostAt = currmove;
                        board[3][to.y] = board[0][to.y];
                        board[0][to.y] = null;
                    }
                }
            }
        } else if (movingPiece instanceof Rook) {
            ((Rook) movingPiece).castleLostAt = currmove;
        } else if (movingPiece instanceof Pawn) {
            if (takenPiece == null && to.x != from.x) { // en-passant checking
                board[to.x][from.y] = null; // capture the pawn
                if (movingPiece.SIDE == 1) blackValue -= 1;
                else whiteValue += 1;
            }
        }

        if (takenPiece != null) {
            if (takenPiece.SIDE == 1) whiteValue -= takenPiece.getValue();
            else blackValue -= takenPiece.getValue();
        }

        if (movingPiece instanceof Pawn || takenPiece != null) draw50moveCounter = 0;
        else draw50moveCounter++;
        currmove.draw50moveCounterStamp = draw50moveCounter;

        board[to.x][to.y] = movingPiece;
        board[from.x][from.y] = null;

        checkGivingBoxes.clear();

        kingCheckByPiece(to, movingPiece.SIDE);
        kingCheckbyOthers(from, movingPiece.SIDE);

        int win = checkWin(movingPiece.SIDE, moves);

        if (win == 11) currmove.checkStatus = '#';
        else if (!checkGivingBoxes.isEmpty()) currmove.checkStatus = '+';

        currmove.currBoardFEN = getCurrBoardFEN(movingPiece.SIDE == 2, moves);

        moves.add(currmove);
        lastMove = currmove;

        return win;
    }

    public Move undoLastMove(ArrayList<Move> moves) {
        Move last = moves.removeLast();

        if (last.movedPiece instanceof Pawn) { // pawn promotion fix
            if (last.to.y == 7)
                whiteValue -= board[last.to.x][last.to.y].getValue() - 1;
            else if (last.to.y == 0)
                blackValue -= board[last.to.x][last.to.y].getValue() - 1;
        }

        if (last.toString().equals("O-O")) {
            ((Rook) board[5][last.to.y]).castleLostAt = null;
            board[7][last.to.y] = board[5][last.to.y];
            board[5][last.to.y] = null;
        } else if (last.toString().equals("O-O-O")) {
            ((Rook) board[3][last.to.y]).castleLostAt = null;
            board[0][last.to.y] = board[3][last.to.y];
            board[3][last.to.y] = null;
        }

        if (last.movedPiece instanceof King) {
            ((King) last.movedPiece).x = last.from.x;
            ((King) last.movedPiece).y = last.from.y;
            if (((King) last.movedPiece).castleLostAt == last) {
                ((King) last.movedPiece).castleLostAt = null;
            }
        } else if (board[last.to.x][last.to.y] instanceof Rook) {
            if (((Rook) last.movedPiece).castleLostAt == last) {
                ((Rook) last.movedPiece).castleLostAt = null;
            }
        } else if (last.movedPiece instanceof Pawn) { // unmove en--passant
            if (last.takenPiece == null && last.to.x != last.from.x) { // en-passant checking
                board[last.to.x][last.from.y] = new Pawn(3 - last.movedPiece.SIDE); // capture the pawn
                if (last.movedPiece.SIDE == 1) blackValue += 1;
                else whiteValue += 1;

            }
        }

        if (last.takenPiece != null) {
            if (last.takenPiece.SIDE == 1) whiteValue += last.takenPiece.getValue();
            else blackValue += last.takenPiece.getValue();
        }

        if (moves.isEmpty()) draw50moveCounter = 0;
        else draw50moveCounter = moves.getLast().draw50moveCounterStamp;

        board[last.from.x][last.from.y] = last.movedPiece;
        board[last.to.x][last.to.y] = last.takenPiece;

        if (moves.isEmpty()) return null;
        else return moves.getLast();
    }

    public void tempMove(Box from, Box to) {
        tempPieces[0] = board[from.x][from.y];
        tempPieces[1] = board[to.x][to.y];
        if (tempPieces[0] instanceof King) {
            ((King) tempPieces[0]).x = to.x;
            ((King) tempPieces[0]).y = to.y;
        } else if (tempPieces[0] instanceof Pawn) {
            if (tempPieces[1] == null && to.x != from.x) { // en-passant checking
                board[to.x][from.y] = null; // capture the pawn
            }
        }
        board[to.x][to.y] = tempPieces[0];
        board[from.x][from.y] = null;
    }

    public void untempMove(Box from, Box to) {
        Piece temp = board[to.x][to.y];
        if (temp instanceof King) {
            ((King) temp).x = from.x;
            ((King) temp).y = from.y;
        } else if (tempPieces[0] instanceof Pawn) { // unmove en--passant
            if (tempPieces[1] == null && to.x != from.x) { // en-passant checking
                board[to.x][from.y] = new Pawn(3 - tempPieces[0].SIDE); // capture the pawn
            }
        }
        board[from.x][from.y] = tempPieces[0];
        board[to.x][to.y] = tempPieces[1];
        tempPieces[0] = null;
        tempPieces[1] = null;
    }

    private boolean checkBound(int x, int y) {
        return x >= 0 && x <= 7 && y >= 0 && y <= 7;
    }

    ;
// *** CONSOLE-BASED INPUT OUTPUT ***
//    public void showBoard() {
//        for (int y = 7; y >= 0; y--) {
//            for (int x = 0; x < 8; x++) {
//
//                Piece i = board[x][y];
//
//                if (i == null) System.out.print(" .  ");
//                else if (i instanceof Pawn) {
//                    if (i.SIDE == 1) System.out.print(" pW ");
//                    else System.out.print(" pB ");
//                } else if (i instanceof Rook) {
//                    if (i.SIDE == 1) System.out.print(" RW ");
//                    else System.out.print(" RB ");
//                } else if (i instanceof Knight) {
//                    if (i.SIDE == 1) System.out.print(" KnW ");
//                    else System.out.print(" KnB ");
//                } else if (i instanceof Bishop) {
//                    if (i.SIDE == 1) System.out.print(" BW ");
//                    else System.out.print(" BB ");
//                } else if (i instanceof King) {
//                    if (i.SIDE == 1) {
//                        if (wKing.inCheck)
//                            System.out.print(" $$ ");
//                        else
//                            System.out.print(" KW ");
//                    } else {
//                        if (bKing.inCheck)
//                            System.out.print(" $$ ");
//                        else
//                            System.out.print(" KB ");
//                    }
//                } else if (i instanceof Queen) {
//                    if (i.SIDE == 1) System.out.print(" QW ");
//                    else System.out.print(" QB ");
//                }
//            }
//            System.out.println();
//        }
//    }
//
//    public void showBoard(ArrayList<Box> legalmoves) {
//
//        for (int y = 7; y >= 0; y--) {
//            for (int x = 0; x < 8; x++) {
//
//                boolean done = false;
//                for (Box i : legalmoves) {
//                    if (i.x == x && i.y == y) {
//                        System.out.print(" ?? ");
//                        done = true;
//                        break;
//                    }
//                }
//                if (done) continue;
//                Piece i = board[x][y];
//
//                if (i == null) System.out.print(" .  ");
//                else if (i instanceof Pawn) {
//                    if (i.SIDE == 1) System.out.print(" pW ");
//                    else System.out.print(" pB ");
//                } else if (i instanceof Rook) {
//                    if (i.SIDE == 1) System.out.print(" RW ");
//                    else System.out.print(" RB ");
//                } else if (i instanceof Knight) {
//                    if (i.SIDE == 1) System.out.print(" KnW ");
//                    else System.out.print(" KnB ");
//                } else if (i instanceof Bishop) {
//                    if (i.SIDE == 1) System.out.print(" BW ");
//                    else System.out.print(" BB ");
//                } else if (i instanceof King) {
//                    if (i.SIDE == 1) {
//                        if (wKing.inCheck)
//                            System.out.print(" $$ ");
//                        else
//                            System.out.print(" KW ");
//                    } else {
//                        if (bKing.inCheck)
//                            System.out.print(" $$ ");
//                        else
//                            System.out.print(" KB ");
//                    }
//                } else if (i instanceof Queen) {
//                    if (i.SIDE == 1) System.out.print(" QW ");
//                    else System.out.print(" QB ");
//                }
//            }
//            System.out.println();
//        }
//    }


    public int checkBlockade(int x, int y, int mySide) {
        if ((board[x][y]) == null) return 0;
        else if (board[x][y].SIDE == mySide) return 1;
        else return -1;
    }

    public boolean kingCheckByPiece(Box box, int SIDE) {
        if (board[box.x][box.y] == null || board[box.x][box.y].SIDE == 3 - SIDE) return false;
// System.out.println(box); printing unnecesarry stuffs, ie unnecessary call of this c=function just while selecting a pawn
        ArrayList<Box> boxes = board[box.x][box.y].pseudoLegalMoves(box.x, box.y, SIDE, this);
//        System.out.println(box);
//        for(Box i:boxes) System.out.println(i.BOXNAME);
        if (SIDE == 1) {
            for (Box i : boxes) {
                if (i.x == bKing.x && i.y == bKing.y) {
                    if (!tempPeriod) {
//                        bKing.inCheck = true;
                        checkGivingBoxes.add(box);
                    }
//                    System.out.println(i.BOXNAME + " checked by " + box.BOXNAME);
                    return true;
                }
            }
        } else if (SIDE == 2) {
            for (Box i : boxes) {
                if (i.x == wKing.x && i.y == wKing.y) {
                    if (!tempPeriod) {
//                        wKing.inCheck = true;
                        checkGivingBoxes.add(box);
                    }
                    return true;
                }
            }
        }

        return false;
    }

    public boolean kingCheckbyOthers(Box box, int SIDE) {
        int x = box.x;
        int y = box.y;
        boolean check = false;

        // Knight checking - Clea code, but not optimized
        int[] d1 = new int[]{+2, -2}, d2 = new int[]{+1, -1};
        for (int i : d1) {
            for (int j : d2) {

                if (checkBound(x + i, y + j)) {
                    if (kingCheckByPiece(new Box(x + i, y + j), SIDE)) check = true;
                }
                if (checkBound(x + j, y + i)) {
                    if (kingCheckByPiece(new Box(x + j, y + i), SIDE)) check = true;
                }

            }
        }

        for (int i = x + 1; i < 8; i++) {
            int res = checkBlockade(i, y, SIDE);
            if (res == -1) break;
            else if (res == 1) {
                if (kingCheckByPiece(new Box(i, y), SIDE)) check = true;
                break;
            }
        }

        for (int i = x - 1; i >= 0; i--) {
            int res = checkBlockade(i, y, SIDE);
            if (res == -1) break;
            else if (res == 1) {
                if (kingCheckByPiece(new Box(i, y), SIDE)) check = true;
                break;
            }
        }

        for (int j = y + 1; j < 8; j++) {
            int res = checkBlockade(x, j, SIDE);
            if (res == -1) break;
            else if (res == 1) {
                if (kingCheckByPiece(new Box(x, j), SIDE)) check = true;
                break;
            }
        }

        for (int j = y - 1; j >= 0; j--) {
            int res = checkBlockade(x, j, SIDE);
            if (res == -1) break;
            else if (res == 1) {
                if (kingCheckByPiece(new Box(x, j), SIDE)) check = true;
                break;
            }
        }

        int[] dx = {1, 1, -1, -1};
        int[] dy = {1, -1, 1, -1};

        for (int dir = 0; dir < 4; dir++) {
            int nx = x + dx[dir];
            int ny = y + dy[dir];

            while (checkBound(nx, ny)) {
                int res = checkBlockade(nx, ny, SIDE);
                if (res == -1) break;
                else if (res == 1) {
                    if (kingCheckByPiece(new Box(nx, ny), SIDE)) {
                        check = true;
                    }
                    Box t = new Box(nx, ny);
                    break;
                }
                nx += dx[dir];
                ny += dy[dir];
            }
        }
        return check;
    }


    public ArrayList<Box> legalMoves(Box box, int SIDE) {

        Piece movingPiece = board[box.x][box.y];
//        if(movingPiece == null) System.out.println(box);
        ArrayList<Box> pseudoMoves = movingPiece.pseudoLegalMoves(box.x, box.y, SIDE, this);

//        for(Box i: pseudoMoves) System.out.print(i + " ");
//        System.out.println();


        if (movingPiece instanceof Pawn && lastMove != null) { // en-passant
            if (lastMove.movedPiece instanceof Pawn) {
                if (Math.abs(lastMove.to.y - lastMove.from.y) == 2) {
                    if (Math.abs(box.x - lastMove.to.x) == 1 && box.y == lastMove.to.y) {
                        pseudoMoves.add(new Box(lastMove.to.x, lastMove.to.y + (lastMove.from.y - lastMove.to.y) / 2));
                    }
                }
            }
        }

        tempPeriod = true;

        if (movingPiece instanceof King) { // Moving King
//            new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION, "EXECUTED").show();
            for (int i = 0; i < pseudoMoves.size(); i++) {
                // pseudo-Move
                tempMove(box, pseudoMoves.get(i));
                if (kingCheckbyOthers(pseudoMoves.get(i), 3 - SIDE)) {
                    untempMove(box, pseudoMoves.get(i));
                    pseudoMoves.remove(i);
                    i--;
                } else untempMove(box, pseudoMoves.get(i));
            }
            // castle-interrupting potential checks
            if (((King) movingPiece).castleLostAt == null) {
                if (!pseudoMoves.contains(new Box(box.x + 1, box.y))) {
                    pseudoMoves.remove(new Box(box.x + 2, box.y));
                }
                if (!pseudoMoves.contains(new Box(box.x - 1, box.y))) {
                    pseudoMoves.remove(new Box(box.x - 2, box.y));
                }
            }

        } else {
            // Rule-out moves that don't block checks - DONE
            if (!checkGivingBoxes.isEmpty()) {
                for (int i = 0; i < pseudoMoves.size(); i++) {
                    // pseudo-Move
                    tempMove(box, pseudoMoves.get(i));
                    boolean untempDone = false;
                    for (Box checker : checkGivingBoxes) {
                        if (kingCheckByPiece(checker, 3 - SIDE)) {
                            untempMove(box, pseudoMoves.get(i));
                            untempDone = true;
                            pseudoMoves.remove(i);
                            i--;
                            break;
                        }
                    }
                    if (!untempDone) untempMove(box, pseudoMoves.get(i));
                }
            }

            // Block movement of Pinned Pieces - DONE
            for (int i = 0; i < pseudoMoves.size(); i++) {
                // pseudo-Move
                tempMove(box, pseudoMoves.get(i));
                if (kingCheckbyOthers(box, 3 - SIDE)) {
                    untempMove(box, pseudoMoves.get(i));
                    pseudoMoves.remove(i);
                    i--;
                } else untempMove(box, pseudoMoves.get(i));
            }
        }
        tempPeriod = false;


        return pseudoMoves;
    }

    public boolean is_insufficient_mat_draw() {
        if (blackValue < 4 && whiteValue < 4) {
            // check if any Pawn remaining
            for (int x = 0; x < 8; x++)
                for (int y = 0; y < 8; y++) {
                    if (board[x][y] instanceof Pawn)
                        return false;
                }
            return true;
        }
        return false;
    }

    public boolean is_threefold_draw(ArrayList<Move> moves){
        if(moves.isEmpty()) return false;

        String target = moves.getLast().currBoardFEN;
        int count = 1;

        for(int i = moves.size() - draw50moveCounter + 1; i < moves.size() - 1; i ++){
            if(moves.get(i).currBoardFEN.equals(target)) count++;
        }

        return count == 3;
    }

    public int checkWin(int SIDE, ArrayList<Move> moves) {
        // check Threefold Repetition Draw
        if (is_threefold_draw(moves)) return 22;

        // check insufficient material draw - must be done before checking stalemate
        if (is_insufficient_mat_draw()) return 23;

        // check 50-move draw (it has to be claimed, not automatic- will modify later)
        // Done- in Game class

        // check not stalemate-draw
        for (int x = 0; x < 8; x++)
            for (int y = 0; y < 8; y++)
                if (board[x][y] != null && board[x][y].SIDE == 3 - SIDE) {
                    ArrayList<Box> possibleMoves = legalMoves(new Box(x, y), 3 - SIDE);

                    if (!possibleMoves.isEmpty()) return 0;
                }

        // check stalemate-draw
        if (checkGivingBoxes.isEmpty()) return 21;

        // default win by Checkmate
        return 11;
    }

// Type 11: Checkmate win
//
//Type 12: Timeout win
//
//Type 21: Stalemate draw
//
//Type 22: Threefold repetition draw-- baki
//
//Type 23: Insufficient material draw
//
//Type 23: insf mat vs timeout Draw-- baki
//
//Type 24: 50-move rule draw (240- claim draw?)
//
//Type 25: Mutual Agreement Draw


}







