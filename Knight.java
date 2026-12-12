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
    public HashMap<MovePair, ArrayList<MovePair>> getKnightMoves(boolean wantOccupied, boolean white, boolean okayInCheck, Square[][] board) {
        HashMap<MovePair, ArrayList<MovePair>> returnArray = new HashMap<>();
        ChessBoard.addUnified(returnArray, board[currentlyOn.row][currentlyOn.col],currentlyOn.row + 2, currentlyOn.col + 1, wantOccupied, true, white, okayInCheck, board);
        ChessBoard.addUnified(returnArray, board[currentlyOn.row][currentlyOn.col],currentlyOn.row + 1, currentlyOn.col + 2, wantOccupied, true, white, okayInCheck, board);
        ChessBoard.addUnified(returnArray, board[currentlyOn.row][currentlyOn.col],currentlyOn.row - 2, currentlyOn.col + 1, wantOccupied, true, white, okayInCheck, board);
        ChessBoard.addUnified(returnArray, board[currentlyOn.row][currentlyOn.col],currentlyOn.row - 1, currentlyOn.col + 2, wantOccupied, true, white, okayInCheck, board);
        ChessBoard.addUnified(returnArray, board[currentlyOn.row][currentlyOn.col],currentlyOn.row + 2, currentlyOn.col - 1, wantOccupied, true, white, okayInCheck, board);
        ChessBoard.addUnified(returnArray, board[currentlyOn.row][currentlyOn.col],currentlyOn.row + 1, currentlyOn.col - 2, wantOccupied, true, white, okayInCheck, board);
        ChessBoard.addUnified(returnArray, board[currentlyOn.row][currentlyOn.col],currentlyOn.row - 2, currentlyOn.col - 1, wantOccupied, true, white, okayInCheck, board);
        ChessBoard.addUnified(returnArray, board[currentlyOn.row][currentlyOn.col],currentlyOn.row - 1, currentlyOn.col - 2, wantOccupied, true, white, okayInCheck, board);
        return returnArray;
    }

    @Override
    public HashMap<MovePair, ArrayList<MovePair>> getValidMoves() {
        return getKnightMoves(false, isWhite, false,ChessBoard.getBoard);
    }

    @Override
    public HashMap<MovePair, ArrayList<MovePair>> getValidCaptures() {
        return getKnightMoves(true, isWhite, false,ChessBoard.getBoard);
    }

    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidNextTurnCaptures() {
        HashMap<MovePair,ArrayList<MovePair>> returnArray = getKnightMoves(false, isWhite, false,ChessBoard.getBoard);
        returnArray.putAll(getKnightMoves(true, isWhite, false,ChessBoard.getBoard));
        returnArray.putAll(getKnightMoves(true, !isWhite, false,ChessBoard.getBoard));
        return returnArray;
    }

    @Override
    public HashMap<MovePair, ArrayList<MovePair>> getAttacksPinned(Square[][] board) {
        return getKnightMoves(true, isWhite, true,board);
    }
}
