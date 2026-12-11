import java.util.ArrayList;
import java.util.HashMap;

public class Knight extends Piece {
    public Knight(Square startingSquare, boolean isWhite) {
        super(startingSquare, isWhite);
        type = "N";
    }

    @Override
    public Piece copyPiece(Square sq) {
        return new Knight(sq, isWhite);
    }

    @Override
    public HashMap<MovePair, ArrayList<MovePair>> getValidMoves() {
        HashMap<MovePair, ArrayList<MovePair>> returnArray = new HashMap<>();
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row + 2, currentlyOn.col + 1, false, true, isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row + 1, currentlyOn.col + 2, false, true, isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row - 2, currentlyOn.col + 1, false, true, isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row - 1, currentlyOn.col + 2, false, true, isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row + 2, currentlyOn.col - 1, false, true, isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row + 1, currentlyOn.col - 2, false, true, isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row - 2, currentlyOn.col - 1, false, true, isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row - 1, currentlyOn.col - 2, false, true, isWhite);
        return returnArray;
    }

    @Override
    public HashMap<MovePair, ArrayList<MovePair>> getValidCaptures() {
        HashMap<MovePair, ArrayList<MovePair>> returnArray = new HashMap<>();
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row + 2, currentlyOn.col + 1, true, true, isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row + 1, currentlyOn.col + 2, true, true, isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row - 2, currentlyOn.col + 1, true, true, isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row - 1, currentlyOn.col + 2, true, true, isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row + 2, currentlyOn.col - 1, true, true, isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row + 1, currentlyOn.col - 2, true, true, isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row - 2, currentlyOn.col - 1, true, true, isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row - 1, currentlyOn.col - 2, true, true, isWhite);
        return returnArray;
    }

    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidNextTurnCaptures() {
        HashMap<MovePair,ArrayList<MovePair>> returnArray = new HashMap<>();
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row + 2, currentlyOn.col + 1, true, true, isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row + 1, currentlyOn.col + 2, true, true, isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row - 2, currentlyOn.col + 1, true, true, isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row - 1, currentlyOn.col + 2, true, true, isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row + 2, currentlyOn.col - 1, true, true, isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row + 1, currentlyOn.col - 2, true, true, isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row - 2, currentlyOn.col - 1, true, true, isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row - 1, currentlyOn.col - 2, true, true, isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row + 2, currentlyOn.col + 1, true, true, !isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row + 1, currentlyOn.col + 2, true, true, !isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row - 2, currentlyOn.col + 1, true, true, !isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row - 1, currentlyOn.col + 2, true, true, !isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row + 2, currentlyOn.col - 1, true, true, !isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row + 1, currentlyOn.col - 2, true, true, !isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row - 2, currentlyOn.col - 1, true, true, !isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row - 1, currentlyOn.col - 2, true, true, !isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row + 2, currentlyOn.col + 1, false, true, isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row + 1, currentlyOn.col + 2, false, true, isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row - 2, currentlyOn.col + 1, false, true, isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row - 1, currentlyOn.col + 2, false, true, isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row + 2, currentlyOn.col - 1, false, true, isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row + 1, currentlyOn.col - 2, false, true, isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row - 2, currentlyOn.col - 1, false, true, isWhite);
        ChessBoard.addIfValid(returnArray, currentlyOn,currentlyOn.row - 1, currentlyOn.col - 2, false, true, isWhite);
        return returnArray;
    }

    @Override
    public HashMap<MovePair, ArrayList<MovePair>> getAttacksPinned(Square[][] board) {
        HashMap<MovePair, ArrayList<MovePair>> returnArray = new HashMap<>();
        ChessBoard.addRegardless(returnArray, currentlyOn,currentlyOn.row + 2, currentlyOn.col + 1, true, true, isWhite, board);
        ChessBoard.addRegardless(returnArray, currentlyOn,currentlyOn.row + 1, currentlyOn.col + 2, true, true, isWhite, board);
        ChessBoard.addRegardless(returnArray, currentlyOn,currentlyOn.row - 2, currentlyOn.col + 1, true, true, isWhite, board);
        ChessBoard.addRegardless(returnArray, currentlyOn,currentlyOn.row - 1, currentlyOn.col + 2, true, true, isWhite, board);
        ChessBoard.addRegardless(returnArray, currentlyOn,currentlyOn.row + 2, currentlyOn.col - 1, true, true, isWhite, board);
        ChessBoard.addRegardless(returnArray, currentlyOn,currentlyOn.row + 1, currentlyOn.col - 2, true, true, isWhite, board);
        ChessBoard.addRegardless(returnArray, currentlyOn,currentlyOn.row - 2, currentlyOn.col - 1, true, true, isWhite, board);
        ChessBoard.addRegardless(returnArray, currentlyOn,currentlyOn.row - 1, currentlyOn.col - 2, true, true, isWhite, board);
        return returnArray;
    }
}
