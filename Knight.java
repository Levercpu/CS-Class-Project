import java.util.ArrayList;
import java.util.HashMap;

public class Knight extends Piece {
    public Knight(Square startingSquare, boolean isWhite) {
        super(startingSquare, isWhite);
        type = "N";
    }

    @Override
    public Piece copyPiece(Square sq) {
        return new Knight(sq, isWhite);
    }
    public HashMap<MovePair, ArrayList<MovePair>> getKnightMoves(boolean wantOccupied, boolean white, boolean okayInCheck) {
        HashMap<MovePair, ArrayList<MovePair>> returnArray = new HashMap<>();
        ChessBoard.addUnified(returnArray, currentlyOn,currentlyOn.row + 2, currentlyOn.col + 1, wantOccupied, true, white, okayInCheck);
        ChessBoard.addUnified(returnArray, currentlyOn,currentlyOn.row + 1, currentlyOn.col + 2, wantOccupied, true, white, okayInCheck);
        ChessBoard.addUnified(returnArray, currentlyOn,currentlyOn.row - 2, currentlyOn.col + 1, wantOccupied, true, white, okayInCheck);
        ChessBoard.addUnified(returnArray, currentlyOn,currentlyOn.row - 1, currentlyOn.col + 2, wantOccupied, true, white, okayInCheck);
        ChessBoard.addUnified(returnArray, currentlyOn,currentlyOn.row + 2, currentlyOn.col - 1, wantOccupied, true, white, okayInCheck);
        ChessBoard.addUnified(returnArray, currentlyOn,currentlyOn.row + 1, currentlyOn.col - 2, wantOccupied, true, white, okayInCheck);
        ChessBoard.addUnified(returnArray, currentlyOn,currentlyOn.row - 2, currentlyOn.col - 1, wantOccupied, true, white, okayInCheck);
        ChessBoard.addUnified(returnArray, currentlyOn,currentlyOn.row - 1, currentlyOn.col - 2, wantOccupied, true, white, okayInCheck);
        return returnArray;
    }

    @Override
    public HashMap<MovePair, ArrayList<MovePair>> getValidMoves() {
        return getKnightMoves(false, isWhite, false);
    }

    @Override
    public HashMap<MovePair, ArrayList<MovePair>> getValidCaptures() {
        return getKnightMoves(true, isWhite, false);
    }

    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidNextTurnCaptures() {
        HashMap<MovePair,ArrayList<MovePair>> returnArray = getKnightMoves(false, isWhite, false);
        returnArray.putAll(getKnightMoves(true, isWhite, false));
        returnArray.putAll(getKnightMoves(true, !isWhite, false));
        return returnArray;
    }

    @Override
    public HashMap<MovePair, ArrayList<MovePair>> getAttacksPinned(Square[][] board) {
        return getKnightMoves(true, isWhite, true);
    }
}
