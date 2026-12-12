import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;


public class Pawn extends Piece {
    public Pawn(Square startingSquare, boolean isWhite) {
        super(startingSquare, isWhite);
        type = "P";
    }

    public Pawn(Square sq, boolean isWhite, boolean hasMoved, boolean justMadeFirstMove) {
        super(sq, isWhite, hasMoved, justMadeFirstMove);
    }

    @Override
    public Piece copyPiece(Square sq) {
        return new Pawn(sq, isWhite, hasMoved, justMadeFirstMove);
    }

    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidMoves() {
        HashMap<MovePair, ArrayList<MovePair>> validPawnMoves = new HashMap<>();
        int nextRow = currentlyOn.row + (isWhite ? -1 : 1);
        if (nextRow < 0 || nextRow >= 8) {
            return validPawnMoves;
        }
        ChessBoard.addUnified(validPawnMoves, currentlyOn, nextRow, currentlyOn.col, false, true, isWhite, false);
        if (!hasMoved && !ChessBoard.getSquareOccupied(nextRow, currentlyOn.col)) {
            ChessBoard.addUnified(validPawnMoves, currentlyOn, currentlyOn.row + (isWhite ? -2 : 2),
                    currentlyOn.col, false, true, isWhite, false);
        }
        return validPawnMoves;

    }
    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidCaptures() {
        HashMap<MovePair,ArrayList<MovePair>> validPawnMoves = new HashMap<>();
        ChessBoard.addUnified(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col+1, true, true, isWhite,false);
        if (currentlyOn.row == (isWhite ? 3 : 4)) {
            if (currentlyOn.col==0) {
                enPassant(validPawnMoves,1);
            } else if (currentlyOn.col>0 && currentlyOn.col < 7) {
                enPassant(validPawnMoves,1);
                enPassant(validPawnMoves,-1);
            } else {
                enPassant(validPawnMoves,-1);
            }
        }
        ChessBoard.addUnified(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col-1, true, true, isWhite,false);
        return validPawnMoves;
    }



    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidNextTurnCaptures() {
        HashMap<MovePair,ArrayList<MovePair>> validPawnMoves = new HashMap<>();
        ChessBoard.addUnified(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col+1, true, true, isWhite,false);
        ChessBoard.addUnified(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col-1, true, true, isWhite,false);
        ChessBoard.addUnified(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col+1, true, true, !isWhite,false);
        ChessBoard.addUnified(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col-1, true, true, !isWhite,false);
        ChessBoard.addUnified(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col+1, false, true, isWhite,false);
        ChessBoard.addUnified(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col-1, false, true, isWhite,false);
        return validPawnMoves;
    }

    @Override
    public HashMap<MovePair, ArrayList<MovePair>> getAttacksPinned(Square[][] board) {
        HashMap<MovePair,ArrayList<MovePair>> validPawnMoves = new HashMap<>();
        ChessBoard.addUnified(validPawnMoves,board[currentlyOn.row][currentlyOn.col],currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col+1, true, true, isWhite, true, board);
        ChessBoard.addUnified(validPawnMoves,board[currentlyOn.row][currentlyOn.col],currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col-1, true, true, isWhite, true, board);
        return validPawnMoves;
    }
    private void enPassant(Square[][] board, HashMap<MovePair, ArrayList<MovePair>> validPawnMoves, int colDel) {
        int targetCol = currentlyOn.col + colDel;
        int targetRow = currentlyOn.row + (isWhite ? -1 : 1);
        if (targetCol < 0 || targetCol >= 8 || targetRow < 0 || targetRow >= 8) {
            return;
        }

        Square adjacent = board[currentlyOn.row][targetCol];
        Square landing = board[targetRow][targetCol];

        if (adjacent.getOccupied()
                && adjacent.getPiece() instanceof Pawn enemyPawn
                && enemyPawn.isWhite != isWhite
                && enemyPawn.justMadeFirstMove
                && !landing.getOccupied()) {
            MovePair epMove = new MovePair(board[currentlyOn.row][currentlyOn.col], landing);
            ArrayList<MovePair> moveList = new ArrayList<>();
            moveList.add(epMove);
            if (moveViableHash(moveList)) {
                validPawnMoves.put(epMove, moveList);
            }
        }
    }
    private void enPassant(HashMap<MovePair, ArrayList<MovePair>> validPawnMoves, int colDel) {
        enPassant(ChessBoard.getBoard,validPawnMoves,colDel);
    }

}
