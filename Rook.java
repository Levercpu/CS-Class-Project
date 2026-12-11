import java.util.ArrayList;

public class Rook extends Piece {
    public Rook(Square startingSquare, boolean isWhite) {
        super(startingSquare, isWhite);
        type = "R";
    }

    @Override
    public ArrayList<Square> getValidMoves() {
        ArrayList<Square> rookMoves = getHorizontalLine();
        rookMoves.addAll(getVerticalLine());
        return rookMoves;
    }

    @Override
    public ArrayList<Square> getValidCaptures() {
        ArrayList<Square> captures = getHorizontalCapturesLegal();
        captures.addAll(getVerticalCapturesLegal());
        return captures;
    }

    @Override
    public ArrayList<Square> getValidAttacksPinned() {
        ArrayList<Square> captures = getHorizontalCapturesIllegal();
        captures.addAll(getVerticalCapturesIllegal());
        return captures;
    }
    /*
    @Override
    public ArrayList<Square> getValidNextTurnCaptures() {
        ArrayList<Square> rookMoves = getHorizontalLineWithExtra();
        rookMoves.addAll(getVerticalLineWithExtra());
        return rookMoves;
    }
    */
}