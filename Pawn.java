import java.util.ArrayList;

public class Pawn extends Piece{
    public Pawn(Square startingSquare, boolean isWhite) {
        super(startingSquare, isWhite);
        type = "P";
    }

    @Override
    public ArrayList<Square> getValidMoves() {
        ArrayList<Square> validPawnMoves = new ArrayList<>();
        ChessBoard.addIfValid(validPawnMoves,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col, false, true, isWhite);
        if (!hasMoved && !ChessBoard.getSquareOccupied(currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col))
            ChessBoard.addIfValid(validPawnMoves,currentlyOn.row + (isWhite ? -2 : 2), currentlyOn.col, false, true, isWhite);
        return validPawnMoves;

    }
    @Override
    public ArrayList<Square> getValidCaptures() {
        ArrayList<Square> validPawnMoves = new ArrayList<>();
        ChessBoard.addIfValid(validPawnMoves,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col+1, true, true, isWhite);
        ChessBoard.addIfValid(validPawnMoves,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col-1, true, true, isWhite);
        return validPawnMoves;
    }
    @Override
    public ArrayList<Square> getValidNextTurnCaptures() {
        ArrayList<Square> validPawnMoves = new ArrayList<>();
        ChessBoard.addIfValid(validPawnMoves,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col+1, true, true, isWhite);
        ChessBoard.addIfValid(validPawnMoves,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col-1, true, true, isWhite);
        ChessBoard.addIfValid(validPawnMoves,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col+1, true, true, !isWhite);
        ChessBoard.addIfValid(validPawnMoves,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col-1, true, true, !isWhite);
        ChessBoard.addIfValid(validPawnMoves,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col+1, false, true, isWhite);
        ChessBoard.addIfValid(validPawnMoves,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col-1, false, true, isWhite);
        return validPawnMoves;
    }

}
