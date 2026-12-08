
import java.util.ArrayList;

public class SuperRook extends Piece {

    public SuperRook(Square startingSquare, boolean isWhite) {
        super(startingSquare, isWhite);
        type = "SR";
    }

    @Override
    public ArrayList<Square> getValidMoves() {
        ArrayList<Square> moves = getHorizontalLine();
        moves.addAll(getVerticalLine());

        ChessBoard.addIfValid(moves, currentlyOn.row + 2, currentlyOn.col + 1, false, true, isWhite);
        ChessBoard.addIfValid(moves, currentlyOn.row + 1, currentlyOn.col + 2, false, true, isWhite);
        ChessBoard.addIfValid(moves, currentlyOn.row - 2, currentlyOn.col + 1, false, true, isWhite);
        ChessBoard.addIfValid(moves, currentlyOn.row - 1, currentlyOn.col + 2, false, true, isWhite);
        ChessBoard.addIfValid(moves, currentlyOn.row + 2, currentlyOn.col - 1, false, true, isWhite);
        ChessBoard.addIfValid(moves, currentlyOn.row + 1, currentlyOn.col - 2, false, true, isWhite);
        ChessBoard.addIfValid(moves, currentlyOn.row - 2, currentlyOn.col - 1, false, true, isWhite);
        ChessBoard.addIfValid(moves, currentlyOn.row - 1, currentlyOn.col - 2, false, true, isWhite);

        return moves;
    }

    @Override
    public ArrayList<Square> getValidCaptures() {
        ArrayList<Square> captures = getHorizontalCaptures();
        captures.addAll(getVerticalCaptures());

        ChessBoard.addIfValid(captures, currentlyOn.row + 2, currentlyOn.col + 1, true, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn.row + 1, currentlyOn.col + 2, true, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn.row - 2, currentlyOn.col + 1, true, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn.row - 1, currentlyOn.col + 2, true, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn.row + 2, currentlyOn.col - 1, true, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn.row + 1, currentlyOn.col - 2, true, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn.row - 2, currentlyOn.col - 1, true, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn.row - 1, currentlyOn.col - 2, true, true, isWhite);

        return captures;
    }

    @Override
    public ArrayList<Square> getValidNextTurnCaptures() {
        ArrayList<Square> captures = getHorizontalLineWithExtra();
        captures.addAll(getVerticalLineWithExtra());

        ChessBoard.addIfValid(captures, currentlyOn.row + 2, currentlyOn.col + 1, true, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn.row + 1, currentlyOn.col + 2, true, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn.row - 2, currentlyOn.col + 1, true, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn.row - 1, currentlyOn.col + 2, true, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn.row + 2, currentlyOn.col - 1, true, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn.row + 1, currentlyOn.col - 2, true, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn.row - 2, currentlyOn.col - 1, true, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn.row - 1, currentlyOn.col - 2, true, true, isWhite);

        ChessBoard.addIfValid(captures, currentlyOn.row + 2, currentlyOn.col + 1, true, true, !isWhite);
        ChessBoard.addIfValid(captures, currentlyOn.row + 1, currentlyOn.col + 2, true, true, !isWhite);
        ChessBoard.addIfValid(captures, currentlyOn.row - 2, currentlyOn.col + 1, true, true, !isWhite);
        ChessBoard.addIfValid(captures, currentlyOn.row - 1, currentlyOn.col + 2, true, true, !isWhite);
        ChessBoard.addIfValid(captures, currentlyOn.row + 2, currentlyOn.col - 1, true, true, !isWhite);
        ChessBoard.addIfValid(captures, currentlyOn.row + 1, currentlyOn.col - 2, true, true, !isWhite);
        ChessBoard.addIfValid(captures, currentlyOn.row - 2, currentlyOn.col - 1, true, true, !isWhite);
        ChessBoard.addIfValid(captures, currentlyOn.row - 1, currentlyOn.col - 2, true, true, !isWhite);

        ChessBoard.addIfValid(captures, currentlyOn.row + 2, currentlyOn.col + 1, false, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn.row + 1, currentlyOn.col + 2, false, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn.row - 2, currentlyOn.col + 1, false, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn.row - 1, currentlyOn.col + 2, false, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn.row + 2, currentlyOn.col - 1, false, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn.row + 1, currentlyOn.col - 2, false, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn.row - 2, currentlyOn.col - 1, false, true, isWhite);
        ChessBoard.addIfValid(captures, currentlyOn.row - 1, currentlyOn.col - 2, false, true, isWhite);

        return captures;
    }
}
