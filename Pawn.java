import java.util.ArrayList;

public class Pawn extends Piece{
    public Pawn(Square startingSquare, boolean isWhite) {
        super(startingSquare, isWhite);
        type = "P";
    }

    @Override
    public ArrayList<Square> getValidMoves() {
        ArrayList<Square> validPawnMoves = new ArrayList<>();
        if (!ChessBoard.getSquareOccupied(currentlyOn.x + (isWhite ? 1 : -1), currentlyOn.y )) {
            validPawnMoves.add(ChessBoard.getSquare(currentlyOn.x + (isWhite ? 1 : -1), currentlyOn.y));
        }
        return validPawnMoves;

    }
    @Override
    public ArrayList<Square> getValidCaptures() {
        return new ArrayList<>(); // TODO: fix
    }
}
