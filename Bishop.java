import java.util.ArrayList;
import java.util.HashMap;

public class Bishop extends Piece{
    /** Creates a new Bishop with various parameters
     * @param startingSquare The square to place the Bishop on
     * @param isWhite True if the Bishop is a white piece and false otherwise
     */
    public Bishop(Square startingSquare, boolean isWhite) {
        super(startingSquare, isWhite);
        type = "B";
    }
    /** Creates a new Bishop piece functionally identical to this one
     * @param square The square that gives an associated positioning of the cloned piece (the piece is placed on a clone of square that has identical instance variables)
     * @return The new Bishop piece functionally identical in terms of instance variables
     */
    @Override
    public Piece copyPiece(Square square) {
        return new Bishop(square, isWhite);
    }
    /** Gets the current ways this piece can legally move
     * @return A HashMap that links each possible move to the list of individual piece moves to execute the move (just the move in all cases except for castling, which needs two moves)
     */
    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidMoves() {
        return getDiagonalLines();
    }
    /** Gets the current ways this piece can legally capture
     * @return A HashMap that links each possible capture to the list of individual piece moves to execute the capture (just one move needed in each ArrayList of the map in this case)
     */
    @Override
    public HashMap<MovePair, ArrayList<MovePair>> getValidCaptures() {
        return getDiagonalCaptures();
    }
    /** Gets the current spaces this piece can legally attack
     * @return A HashMap that links each possible capture to the list of individual piece moves to execute the attack (just one move needed in each ArrayList of the map in this case)
     */
    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidNextTurnCaptures() {
        return getDiagonalLinesWithExtra();
    }
    /** Gets the current spaces this piece is threatening, regardless of legality (useful for checks)
     * @param board The simulated board over which the squares are tracked
     * @return A HashMap that links each possible threat to the list of individual piece moves to execute the threat (just one move needed in each ArrayList of the map in this case)
     */
    @Override
    public HashMap<MovePair, ArrayList<MovePair>> getAttacksPinned(Square[][] board) {
        return getDiagonalCapturesPinned(board);
    }
}
