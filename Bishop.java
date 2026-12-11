import java.util.ArrayList;
import java.util.HashMap;

public class Bishop extends Piece{
    public Bishop(Square startingSquare, boolean isWhite) {
        super(startingSquare, isWhite);
        type = "B";
    }

    @Override
    public Piece copyPiece(Square sq) {
        return new Bishop(sq, isWhite);
    }

    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidMoves() {
        return getDiagonalLines();
    }
    
    @Override


    public HashMap<MovePair, ArrayList<MovePair>> getValidCaptures() {
        return getDiagonalCaptures();
    }
    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidNextTurnCaptures() {
        return getDiagonalLinesWithExtra();
    }

    @Override
    public HashMap<MovePair, ArrayList<MovePair>> getAttacksPinned(Square[][] board) {
        return getDiagonalCapturesPinned(board);
    }
}
