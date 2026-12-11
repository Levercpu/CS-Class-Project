import java.util.ArrayList;
import java.util.HashMap;

public class Queen extends Piece {
    public Queen(Square startingSquare, boolean isWhite) {
        super(startingSquare, isWhite);
        type = "Q";
    }

    @Override
    public Piece copyPiece(Square sq) {
        return new Queen(sq, isWhite);
    }

    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidMoves() {
        HashMap<MovePair,ArrayList<MovePair>> queenMoves = getHorizontalLine();
        queenMoves.putAll(getVerticalLine());
        queenMoves.putAll(getDiagonalLines());
        return queenMoves;
    }
    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidCaptures() {
        HashMap<MovePair,ArrayList<MovePair>> captures = getHorizontalCaptures();
        
        captures.putAll(getVerticalCaptures());
        captures.putAll(getDiagonalCaptures()); // ....twice? why?
        return captures;
    }
    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidNextTurnCaptures() {
        HashMap<MovePair,ArrayList<MovePair>> queenMoves = getHorizontalLineWithExtra();
        queenMoves.putAll(getVerticalLineWithExtra());
        queenMoves.putAll(getDiagonalLinesWithExtra());
        return queenMoves;
    }

    @Override
    public HashMap<MovePair, ArrayList<MovePair>> getAttacksPinned(Square[][] board) {
        HashMap<MovePair,ArrayList<MovePair>> queenMoves = getHorizontalCapturesPinned(board);
        queenMoves.putAll(getVerticalCapturesPinned(board));
        queenMoves.putAll(getDiagonalCapturesPinned(board));
        return queenMoves;
    }

}
