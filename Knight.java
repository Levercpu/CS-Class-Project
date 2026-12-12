import java.util.ArrayList;
import java.util.HashMap;

/**
 * Represents a knight chess piece.
 */
public class Knight extends Piece {
    /** Creates a new Knight with various parameters
     * @param startingSquare The square to place the Knight on
     * @param isWhite True if the Knight is a white piece and false otherwise
     */
    public Knight(Square startingSquare, boolean isWhite) {
        super(startingSquare, isWhite);
        type = "N";
    }
    /** Creates a new King piece 
     * @param sq The square that gives an associated positioning of the cloned piece (the piece is placed on a clone of sq that has identical instance variables)
     * @return The new King piece functionally identical in terms of instance variables
     */
    @Override
    public Piece copyPiece(Square sq) {
        return new Knight(sq, isWhite);
    }

    /**
     * Calculates knight moves for a board.
     *
     * @param wantOccupied whether destination squares must be occupied
     * @param white whether moves should target White pieces
     * @param okayInCheck whether moves may be evaluated while in check
     * @param board the board to evaluate
     * @return valid knight moves mapped to their move sequences
     */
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
    /** Gets the current ways this piece can legally move
     * @return A HashMap that links each possible move to the list of individual piece moves to execute the move 
     */
    @Override
    public HashMap<MovePair, ArrayList<MovePair>> getValidMoves() {
        return getKnightMoves(false, isWhite, false,ChessBoard.getBoard);
    }
    /** Gets the ways this piece can legally capture at current moment
     * @return A HashMap that links each possible capture to the list of individual piece moves to execute the capture 
     */
    @Override
    public HashMap<MovePair, ArrayList<MovePair>> getValidCaptures() {
        return getKnightMoves(true, isWhite, false,ChessBoard.getBoard);
    }
    /** Gets the spaces this piece can legally attack
     * @return A HashMap that links each possible capture to the list of individual piece moves to execute the attack 
     */
    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidNextTurnCaptures() {
        HashMap<MovePair,ArrayList<MovePair>> returnArray = getKnightMoves(false, isWhite, false,ChessBoard.getBoard);
        returnArray.putAll(getKnightMoves(true, isWhite, false,ChessBoard.getBoard));
        returnArray.putAll(getKnightMoves(true, !isWhite, false,ChessBoard.getBoard));
        return returnArray;
    }
    /** Gets the current spaces this piece is threatening, even if move is illegally defined as in the game.
     * @param board The simulated board over which the squares are tracked
     * @return A HashMap that links each possible threat to the list of individual piece moves to execute the threat (just one move needed in each ArrayList of the map in this case)
     */
    @Override
    public HashMap<MovePair, ArrayList<MovePair>> getAttacksPinned(Square[][] board) {
        return getKnightMoves(true, isWhite, true,board);
    }
}
