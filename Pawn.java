import java.util.ArrayList;

public class Pawn extends Piece{
    public Pawn(Square startingSquare, boolean isWhite) {
        super(startingSquare, isWhite);
        type = "P";
    }

    @Override
    public ArrayList<Square> getValidMoves() {
        ArrayList<Square> validPawnMoves = new ArrayList<>();
        if (!ChessBoard.getSquareOccupied(currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col)) {
            validPawnMoves.add(ChessBoard.getSquare(currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col));
        }
        if (!hasMoved && !ChessBoard.getSquareOccupied(currentlyOn.row + (isWhite ? -2 : 2), currentlyOn.col))
            validPawnMoves.add(ChessBoard.getSquare(currentlyOn.row + (isWhite ? -2 : 2), currentlyOn.col));
        return validPawnMoves;

    }
    @Override
    public ArrayList<Square> getValidCaptures() {
        return new ArrayList<>(); // TODO: fix
    }
}
