import java.util.ArrayList;
import java.util.HashMap;

public class Pawn extends Piece{
    public Pawn(Square startingSquare, boolean isWhite) {
        super(startingSquare, isWhite);
        type = "P";
    }

    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidMoves() {
        HashMap<MovePair,ArrayList<MovePair>> validPawnMoves = new HashMap<>();
        ChessBoard.addIfValid(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col, false, true, isWhite);
        if (!hasMoved && !ChessBoard.getSquareOccupied(currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col))
            ChessBoard.addIfValid(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -2 : 2), currentlyOn.col, false, true, isWhite);
        return validPawnMoves;

    }
    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidCaptures() {
        HashMap<MovePair,ArrayList<MovePair>> validPawnMoves = new HashMap<>();
        ChessBoard.addIfValid(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col+1, true, true, isWhite);
        ChessBoard.addIfValid(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col-1, true, true, isWhite);
        return validPawnMoves;
    }
    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidNextTurnCaptures() {
        HashMap<MovePair,ArrayList<MovePair>> validPawnMoves = new HashMap<>();
        ChessBoard.addIfValid(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col+1, true, true, isWhite);
        ChessBoard.addIfValid(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col-1, true, true, isWhite);
        ChessBoard.addIfValid(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col+1, true, true, !isWhite);
        ChessBoard.addIfValid(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col-1, true, true, !isWhite);
        ChessBoard.addIfValid(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col+1, false, true, isWhite);
        ChessBoard.addIfValid(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col-1, false, true, isWhite);
        return validPawnMoves;
    }

}
