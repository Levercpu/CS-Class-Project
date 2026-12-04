import java.util.ArrayList;

public class King extends Piece {
    public King(Square startingSquare, boolean isWhite) {
        super(startingSquare, isWhite);
        type = "K";
    }

    public ArrayList<Square> getValidMoves() {
        ArrayList<Square> kingMoves = new ArrayList<Square>();
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                kingMoves.add(ChessBoard.getSquare(currentlyOn.row + x, currentlyOn.col + y));
            }
        }
        return kingMoves;
    }

    @Override
    public ArrayList<Square> getValidCaptures() {
        ArrayList<Square> captures = getValidMoves();
        getValidMoves().remove(currentlyOn);
        return captures;
    }
}
