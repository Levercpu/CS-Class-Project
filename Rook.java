import java.util.ArrayList;
import java.util.HashMap;

/**
 * Represents a rook chess piece.
 */
public class Rook extends Piece {
    /** Creates a new Rook with various parameters
     * @param startingSquare The square to place the Rook on
     * @param isWhite True if the Rook is a white piece and false otherwise
     */
    public Rook(Square startingSquare, boolean isWhite) {
        super(startingSquare, isWhite);
        type = "R";
    }
    /** Creates a new Rook piece functionally identical to this one
     * @param sq The square that gives an associated positioning of the cloned piece (the piece is placed on a clone of sq that has identical instance variables)
     * @return The new Rook piece functionally identical in terms of instance variables
     */
    @Override
    public Piece copyPiece(Square sq) {
        return new Rook(sq, isWhite);
    }
    /** Gets the current ways this piece can legally move
     * @return A HashMap that links each possible move to the list of individual piece moves to execute the move (just the move in all cases except for castling, which needs two moves)
     */
    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidMoves() {
        HashMap<MovePair,ArrayList<MovePair>> rookMoves = getHorizontalLine();
        rookMoves.putAll(getVerticalLine());
        return rookMoves;
    }
    /** Gets the current ways this piece can legally capture
     * @return A HashMap that links each possible capture to the list of individual piece moves to execute the capture (just one move needed in each ArrayList of the map in this case)
     */
    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidCaptures() {
        HashMap<MovePair,ArrayList<MovePair>> captures = getHorizontalCaptures();
        captures.putAll(getVerticalCaptures());
        return captures;
    }
    /** Gets the current spaces this piece can legally attack
     * @return A HashMap that links each possible capture to the list of individual piece moves to execute the attack (just one move needed in each ArrayList of the map in this case)
     */
    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidNextTurnCaptures() {
        HashMap<MovePair,ArrayList<MovePair>> rookMoves = getHorizontalLineWithExtra();
        rookMoves.putAll(getVerticalLineWithExtra());
        return rookMoves;
    }
    /** Gets the current spaces this piece is threatening, regardless of legality (useful for checks)
     * @param board The simulated board over which the squares are tracked
     * @return A HashMap that links each possible threat to the list of individual piece moves to execute the threat (just one move needed in each ArrayList of the map in this case)
     */
    @Override
    public HashMap<MovePair, ArrayList<MovePair>> getAttacksPinned(Square[][] board) {
        HashMap<MovePair,ArrayList<MovePair>> rookMoves = getHorizontalCapturesPinned(board);
        rookMoves.putAll(getVerticalCapturesPinned(board));
        return rookMoves;
    }
}