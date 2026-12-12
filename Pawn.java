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
        HashMap<MovePair,ArrayList<MovePair>> validPawnMoves = new HashMap<>();
        ChessBoard.addUnified(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col, false, true, isWhite,false);
        if (!hasMoved && !ChessBoard.getSquareOccupied(currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col))
            ChessBoard.addUnified(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -2 : 2), currentlyOn.col, false, true, isWhite,false);
        return validPawnMoves;

    }
    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidCaptures() {
        HashMap<MovePair,ArrayList<MovePair>> validPawnMoves = new HashMap<>();
        ChessBoard.addUnified(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col+1, true, true, isWhite,false);
        if (currentlyOn.row == (isWhite ? 3 : 4)) {
            if (currentlyOn.col==0) {
                simplePawnCapture(validPawnMoves,1);
            } else if (currentlyOn.col>0 && currentlyOn.col < 7) {
                simplePawnCapture(validPawnMoves,1);
                simplePawnCapture(validPawnMoves,-1);
            } else {
                simplePawnCapture(validPawnMoves,-1);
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
        if (currentlyOn.row == (isWhite ? 3 : 4)) {
            if (currentlyOn.col==0) {
                simplePawnCapture(board, validPawnMoves,1);
            } else if (currentlyOn.col>0 && currentlyOn.col < 7) {
                simplePawnCapture(board, validPawnMoves,1);
                simplePawnCapture(board, validPawnMoves,-1);
            } else {
                simplePawnCapture(board, validPawnMoves,1);
            }
        }
        ChessBoard.addUnified(validPawnMoves,board[currentlyOn.row][currentlyOn.col],currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col-1, true, true, isWhite, true, board);
        return validPawnMoves;
    }
    private void simplePawnCapture(Square[][] board,HashMap<MovePair, ArrayList<MovePair>> validPawnMoves, int colDel) {
        if (board[currentlyOn.row][currentlyOn.col+colDel].getOccupied() && board[currentlyOn.row][currentlyOn.col+colDel].getPiece() instanceof Pawn
                && board[currentlyOn.row][currentlyOn.col+colDel].getPiece().justMadeFirstMove) {
            MovePair m1 = new MovePair(currentlyOn, board[currentlyOn.row][currentlyOn.col+colDel]);
            MovePair m2 = new MovePair(board[currentlyOn.row][currentlyOn.col+colDel], board[currentlyOn.row][currentlyOn.col+colDel]);
            MovePair mRepresentative = new MovePair(currentlyOn, board[currentlyOn.row][currentlyOn.col+colDel]);
            validPawnMoves.put(mRepresentative, new ArrayList<>(Arrays.asList(m1,m2)));
        }
    }
    private void simplePawnCapture(HashMap<MovePair, ArrayList<MovePair>> validPawnMoves, int colDel) {
        simplePawnCapture(ChessBoard.getBoard,validPawnMoves,colDel);
    }

}
