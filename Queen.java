import java.util.ArrayList;

public class Queen extends Piece {
    public Queen(Square startingSquare, boolean isWhite) {
        super(startingSquare, isWhite);
        type = "Q";
    }

    @Override
    public ArrayList<Square> getValidMoves() {
        ArrayList<Square> queenMoves = getHorizontalLine();
        queenMoves.addAll(getVerticalLine());
        queenMoves.addAll(getDiagonalLines());
        return queenMoves;
    }
    @Override
    public ArrayList<Square> getValidCaptures() {
        ArrayList<Square> captures = getHorizontalCaptures();
        
        captures.addAll(getVerticalCaptures());
        captures.addAll(getDiagonalCaptures()); // ....twice? why?
        return captures;
    }
    @Override
    public ArrayList<Square> getValidNextTurnCaptures() {
        ArrayList<Square> queenMoves = getHorizontalLineWithExtra();
        queenMoves.addAll(getVerticalLineWithExtra());
        queenMoves.addAll(getDiagonalLinesWithExtra());
        return queenMoves;
    }

}
