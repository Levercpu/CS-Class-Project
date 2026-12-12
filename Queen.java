import java.util.ArrayList;
import java.util.HashMap;

public class Queen extends Piece {
    /** Creates a new queen with various parameters
     * @param startingSquare The square to place the Queen on
     * @param isWhite True if the Queen is a white piece and false otherwise
     */
    public Queen(Square startingSquare, boolean isWhite) {
        super(startingSquare, isWhite);
        type = "Q";
    }

    /** Creates a new queen piece functionally identical to this one
     * @param sq The square that gives an associated positioning of the cloned piece (the piece is placed on a clone of sq that has identical instance variables)
     * @return The new Queen piece functionally identical in terms of instance variables
     */
    @Override
    public Piece copyPiece(Square sq) {
        return new Queen(sq, isWhite);
    }

    /** Gets the current ways this piece can legally move
     * @return A HashMap that links each possible move to the list of individual piece moves to execute the move (just the move in all cases except for castling, which needs two moves)
     */
    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidMoves() {
        HashMap<MovePair,ArrayList<MovePair>> queenMoves = getHorizontalLine();
        queenMoves.putAll(getVerticalLine());
        queenMoves.putAll(getDiagonalLines());
        return queenMoves;
    }

    /** Gets the current ways this piece can legally capture
     * @return A HashMap that links each possible capture to the list of individual piece moves to execute the capture (just one move needed in each ArrayList of the map in this case)
     */
    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidCaptures() {
        HashMap<MovePair,ArrayList<MovePair>> captures = getHorizontalCaptures();
        captures.putAll(getVerticalCaptures());
        captures.putAll(getDiagonalCaptures()); // ....twice? why?
        return captures;
    }

    /** Gets the current spaces this piece can legally attack
     * @return A HashMap that links each possible capture to the list of individual piece moves to execute the attack (just one move needed in each ArrayList of the map in this case)
     */
    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidNextTurnCaptures() {
        HashMap<MovePair,ArrayList<MovePair>> queenMoves = getHorizontalLineWithExtra();
        queenMoves.putAll(getVerticalLineWithExtra());
        queenMoves.putAll(getDiagonalLinesWithExtra());
        return queenMoves;
    }

    /** Gets the current spaces this piece is threatening, regardless of legality (useful for checks)
     * @param board The simulated board over which the squares are tracked
     * @return A HashMap that links each possible threat to the list of individual piece moves to execute the threat (just one move needed in each ArrayList of the map in this case)
     */
    @Override
    public HashMap<MovePair, ArrayList<MovePair>> getAttacksPinned(Square[][] board) {
        HashMap<MovePair,ArrayList<MovePair>> queenMoves = getHorizontalCapturesPinned(board);
        queenMoves.putAll(getVerticalCapturesPinned(board));
        queenMoves.putAll(getDiagonalCapturesPinned(board));
        return queenMoves;
    }

}
