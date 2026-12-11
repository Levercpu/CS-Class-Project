import java.util.ArrayList;

public class Pawn extends Piece{
    public Pawn(Square startingSquare, boolean isWhite) {
        super(startingSquare, isWhite);
        type = "P";
    }

    @Override
    public ArrayList<Square> getValidMoves() {
        ArrayList<Square> validPawnMoves = new ArrayList<>();
        if (ChessBoard.isValidSquareCoords(currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col, false, isWhite) && moveViable(ChessBoard.getBoard.clone(), ChessBoard.getSquare(currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col))) {
            validPawnMoves.add(ChessBoard.getSquare(currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col));
        }
        if (!hasMoved) {
            if (ChessBoard.isValidSquareCoords(currentlyOn.row + (isWhite ? -2 : 2), currentlyOn.col, false, isWhite && moveViable(ChessBoard.getBoard.clone(), ChessBoard.getSquare(currentlyOn.row + (isWhite ? -2 : 2), currentlyOn.col)))) {
                validPawnMoves.add(ChessBoard.getSquare(currentlyOn.row + (isWhite ? -2 : 2), currentlyOn.col));
            }
        }
        return validPawnMoves;

    }
    @Override
    public ArrayList<Square> getValidCaptures() {
        ArrayList<Square> validPawnMoves = new ArrayList<>();
        if (ChessBoard.isValidSquareCoords(currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col+1, true, isWhite) && moveViable(ChessBoard.getBoard, ChessBoard.getSquare(currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col + 1))) {
            validPawnMoves.add(ChessBoard.getSquare(currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col+1));
        }
        if (ChessBoard.isValidSquareCoords(currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col-1, true, isWhite) && moveViable(ChessBoard.getBoard, ChessBoard.getSquare(currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col - 1))) {
            validPawnMoves.add(ChessBoard.getSquare(currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col-1));
        }
        return validPawnMoves;
    }

    /*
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
    */

    @Override
    public ArrayList<Square> getValidAttacksPinned() {
        ArrayList<Square> validPawnMoves = new ArrayList<>();
        if (ChessBoard.isValidSquareCoords(currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col+1, true, isWhite)) {
            validPawnMoves.add(ChessBoard.getSquare(currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col+1));
        }
        if (ChessBoard.isValidSquareCoords(currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col-1, true, isWhite)) {
            validPawnMoves.add(ChessBoard.getSquare(currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col-1));
        }
        return validPawnMoves;
    }
}
