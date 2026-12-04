import java.util.ArrayList;

public class Knight extends  Piece{
    public Knight(Square startingSquare, boolean isWhite) {
        super(startingSquare, isWhite);
        type = "N";
    }

    @Override
    public ArrayList<Square> getValidMoves() {
        return new ArrayList<>(); // TODO: fix
    }
    @Override
    public ArrayList<Square> getValidCaptures() {
        return new ArrayList<>(); // TODO: fix
    }
}
