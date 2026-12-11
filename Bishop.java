import java.util.ArrayList;

public class Bishop extends Piece{
    public Bishop(Square startingSquare, boolean isWhite) {
        super(startingSquare, isWhite);
        type = "B";
    }
    @Override
    public ArrayList<Square> getValidMoves() {
        ArrayList<Square> bishopMoves = getDiagonalLines();
        return bishopMoves;
    }
    
    @Override
    public ArrayList<Square> getValidCaptures() {
        return getDiagonalCapturesLegal();
    }

    @Override
    public ArrayList<Square> getValidAttacksPinned() {
        return getDiagonalCapturesIllegal();
    }
    /*
    @Override
    public ArrayList<Square> getValidNextTurnCaptures() {
        return getDiagonalLinesWithExtra();
    }
    */
}
