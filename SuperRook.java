
import java.util.ArrayList;
import java.util.HashMap;

public class SuperRook extends Piece {

    public SuperRook(Square startingSquare, boolean isWhite) {
        super(startingSquare, isWhite);
        type = "SR";
    }

    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidMoves() {
        HashMap<MovePair,ArrayList<MovePair>> moves = getHorizontalLine();
        moves.putAll(getVerticalLine());

        ChessBoard.addIfValid(moves, currentlyOn,currentlyOn.row + 2, currentlyOn.col + 1, false, true, isWhite);
        ChessBoard.addIfValid(moves,currentlyOn, currentlyOn.row + 1, currentlyOn.col + 2, false, true, isWhite);
        ChessBoard.addIfValid(moves,currentlyOn, currentlyOn.row - 2, currentlyOn.col + 1, false, true, isWhite);
        ChessBoard.addIfValid(moves,currentlyOn, currentlyOn.row - 1, currentlyOn.col + 2, false, true, isWhite);
        ChessBoard.addIfValid(moves,currentlyOn, currentlyOn.row + 2, currentlyOn.col - 1, false, true, isWhite);
        ChessBoard.addIfValid(moves,currentlyOn, currentlyOn.row + 1, currentlyOn.col - 2, false, true, isWhite);
        ChessBoard.addIfValid(moves,currentlyOn, currentlyOn.row - 2, currentlyOn.col - 1, false, true, isWhite);
        ChessBoard.addIfValid(moves,currentlyOn, currentlyOn.row - 1, currentlyOn.col - 2, false, true, isWhite);

        return moves;
    }

    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidCaptures() {
        HashMap<MovePair,ArrayList<MovePair>> captures = getHorizontalCaptures();
        captures.putAll(getVerticalCaptures());

        ChessBoard.addIfValid(captures, currentlyOn, currentlyOn.row + 2, currentlyOn.col + 1, true, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn, currentlyOn.row + 1, currentlyOn.col + 2, true, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn, currentlyOn.row - 2, currentlyOn.col + 1, true, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn, currentlyOn.row - 1, currentlyOn.col + 2, true, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn, currentlyOn.row + 2, currentlyOn.col - 1, true, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn, currentlyOn.row + 1, currentlyOn.col - 2, true, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn, currentlyOn.row - 2, currentlyOn.col - 1, true, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn, currentlyOn.row - 1, currentlyOn.col - 2, true, true, isWhite);

        return captures;
    }

    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidNextTurnCaptures() {
        HashMap<MovePair,ArrayList<MovePair>> captures = getHorizontalLineWithExtra();
        captures.putAll(getVerticalLineWithExtra());

        ChessBoard.addIfValid(captures, currentlyOn, currentlyOn.row + 2, currentlyOn.col + 1, true, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn, currentlyOn.row + 1, currentlyOn.col + 2, true, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn, currentlyOn.row - 2, currentlyOn.col + 1, true, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn, currentlyOn.row - 1, currentlyOn.col + 2, true, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn, currentlyOn.row + 2, currentlyOn.col - 1, true, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn, currentlyOn.row + 1, currentlyOn.col - 2, true, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn, currentlyOn.row - 2, currentlyOn.col - 1, true, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn, currentlyOn.row - 1, currentlyOn.col - 2, true, true, isWhite);

        ChessBoard.addIfValid(captures, currentlyOn, currentlyOn.row + 2, currentlyOn.col + 1, true, true, !isWhite);
        ChessBoard.addIfValid(captures, currentlyOn, currentlyOn.row + 1, currentlyOn.col + 2, true, true, !isWhite);
        ChessBoard.addIfValid(captures, currentlyOn, currentlyOn.row - 2, currentlyOn.col + 1, true, true, !isWhite);
        ChessBoard.addIfValid(captures, currentlyOn, currentlyOn.row - 1, currentlyOn.col + 2, true, true, !isWhite);
        ChessBoard.addIfValid(captures, currentlyOn, currentlyOn.row + 2, currentlyOn.col - 1, true, true, !isWhite);
        ChessBoard.addIfValid(captures, currentlyOn, currentlyOn.row + 1, currentlyOn.col - 2, true, true, !isWhite);
        ChessBoard.addIfValid(captures, currentlyOn, currentlyOn.row - 2, currentlyOn.col - 1, true, true, !isWhite);
        ChessBoard.addIfValid(captures, currentlyOn, currentlyOn.row - 1, currentlyOn.col - 2, true, true, !isWhite);

        ChessBoard.addIfValid(captures, currentlyOn, currentlyOn.row + 2, currentlyOn.col + 1, false, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn, currentlyOn.row + 1, currentlyOn.col + 2, false, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn, currentlyOn.row - 2, currentlyOn.col + 1, false, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn, currentlyOn.row - 1, currentlyOn.col + 2, false, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn, currentlyOn.row + 2, currentlyOn.col - 1, false, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn, currentlyOn.row + 1, currentlyOn.col - 2, false, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn, currentlyOn.row - 2, currentlyOn.col - 1, false, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn, currentlyOn.row - 1, currentlyOn.col - 2, false, true, isWhite);

        return captures;
    }

    @Override
    public HashMap<MovePair, ArrayList<MovePair>> getAttacksPinned(Square[][] board) {
        return null;
    }
}
