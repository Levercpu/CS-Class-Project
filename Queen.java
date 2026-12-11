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
    public ArrayList<Square> getValidAttacksPinned() {
        ArrayList<Square> queenMoves = getHorizontalCapturesIllegal();
        queenMoves.addAll(getVerticalCapturesIllegal());
        queenMoves.addAll(getDiagonalCapturesIllegal());
        return queenMoves;
    }
    @Override
    public ArrayList<Square> getValidCaptures() {
        ArrayList<Square> captures = getHorizontalCapturesLegal();
        captures.addAll(getVerticalCapturesLegal());
        captures.addAll(getDiagonalCapturesLegal());
        return captures;
    }
    /*
    @Override
    public ArrayList<Square> getValidNextTurnCaptures() {
        ArrayList<Square> queenMoves = getHorizontalLineWithExtra();
        queenMoves.addAll(getVerticalLineWithExtra());
        queenMoves.addAll(getDiagonalLinesWithExtra());
        return queenMoves;
    }
    */

}
