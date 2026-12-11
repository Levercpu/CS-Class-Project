import java.util.ArrayList;
import java.util.HashMap;

public class Rook extends Piece {
    public Rook(Square startingSquare, boolean isWhite) {
        super(startingSquare, isWhite);
        type = "R";
    }

    @Override
    public Piece copyPiece(Square sq) {
        return new Rook(sq, isWhite);
    }

    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidMoves() {
        HashMap<MovePair,ArrayList<MovePair>> rookMoves = getHorizontalLine();
        rookMoves.putAll(getVerticalLine());
        return rookMoves;
    }

    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidCaptures() {
        HashMap<MovePair,ArrayList<MovePair>> captures = getHorizontalCaptures();
        captures.putAll(getVerticalCaptures());
        return captures;
    }
    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidNextTurnCaptures() {
        HashMap<MovePair,ArrayList<MovePair>> rookMoves = getHorizontalLineWithExtra();
        rookMoves.putAll(getVerticalLineWithExtra());
        return rookMoves;
    }

    @Override
    public HashMap<MovePair, ArrayList<MovePair>> getAttacksPinned(Square[][] board) {
        HashMap<MovePair,ArrayList<MovePair>> rookMoves = getHorizontalCapturesPinned(board);
        rookMoves.putAll(getVerticalCapturesPinned(board));
        return rookMoves;
    }
}