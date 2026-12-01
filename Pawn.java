import java.util.ArrayList;

public class Pawn extends Piece{
    public Pawn(Square startingSquare, boolean isWhite) {
        super(startingSquare, isWhite);
        type = "P";
    }

    @Override
    public ArrayList<Square> getValidMoves() {
        return null; // TODO: fix
    }
    @Override
    public ArrayList<Square> getValidCaptures() {
        return null; // TODO: fix
    }
}
