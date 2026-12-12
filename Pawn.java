import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;


public class Pawn extends Piece {
    /** Creates a new Pawn with various parameters
     * @param startingSquare The square to place the Pawn on
     * @param isWhite True if the Pawn is a white piece and false otherwise
     */
    public Pawn(Square startingSquare, boolean isWhite) {
        super(startingSquare, isWhite);
        type = "P";
    }

    public Pawn(Square sq, boolean isWhite, boolean hasMoved, boolean justMadeFirstMove) {
        super(sq, isWhite, hasMoved, justMadeFirstMove);
    }
    /** Creates a new Rook piece functionally identical to this one
     * @param sq The square that gives an associated positioning of the cloned piece (the piece is placed on a clone of sq that has identical instance variables)
     * @return The new Pawn piece functionally identical in terms of instance variables
     */
    @Override
    public Piece copyPiece(Square sq) {
        return new Pawn(sq, isWhite, hasMoved, justMadeFirstMove);
    }
    /** Gets the current ways this piece can legally move
     * @return A HashMap that links each possible move to the list of individual piece moves to execute the move (just the move in all cases except for castling, which needs two moves)
     */
    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidMoves() {
        HashMap<MovePair,ArrayList<MovePair>> validPawnMoves = new HashMap<>();
        ChessBoard.addUnified(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col, false, true, isWhite,false);
        if (!hasMoved && !ChessBoard.getSquareOccupied(currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col))
            ChessBoard.addUnified(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -2 : 2), currentlyOn.col, false, true, isWhite,false);
        return validPawnMoves;

    }
    /** Gets the current ways this piece can legally capture
     * @return A HashMap that links each possible capture to the list of individual piece moves to execute the capture (just one move needed in each ArrayList of the map in this case)
     */
    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidCaptures() {
        HashMap<MovePair,ArrayList<MovePair>> validPawnMoves = new HashMap<>();
        ChessBoard.addUnified(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col+1, true, true, isWhite,false);
        if (currentlyOn.row == (isWhite ? 3 : 4)) {
            if (currentlyOn.col==0) {
                enPassant(validPawnMoves,1);
            } else if (currentlyOn.col>0 && currentlyOn.col < 7) {
                enPassant(validPawnMoves,1);
                enPassant(validPawnMoves,-1);
            } else {
                enPassant(validPawnMoves,-1);
            }
        }
        ChessBoard.addUnified(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col-1, true, true, isWhite,false);
        return validPawnMoves;
    }


    /** Gets the current spaces this piece can legally attack
     * @return A HashMap that links each possible capture to the list of individual piece moves to execute the attack (just one move needed in each ArrayList of the map in this case)
     */
    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidNextTurnCaptures() {
        HashMap<MovePair,ArrayList<MovePair>> validPawnMoves = new HashMap<>();
        ChessBoard.addUnified(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col+1, true, true, isWhite,false);
        ChessBoard.addUnified(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col-1, true, true, isWhite,false);
        ChessBoard.addUnified(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col+1, true, true, !isWhite,false);
        ChessBoard.addUnified(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col-1, true, true, !isWhite,false);
        ChessBoard.addUnified(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col+1, false, true, isWhite,false);
        ChessBoard.addUnified(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col-1, false, true, isWhite,false);
        return validPawnMoves;
    }
    /** Gets the current spaces this piece is threatening, regardless of legality (useful for checks)
     * @param board The simulated board over which the squares are tracked
     * @return A HashMap that links each possible threat to the list of individual piece moves to execute the threat (just one move needed in each ArrayList of the map in this case)
     */
    @Override
    public HashMap<MovePair, ArrayList<MovePair>> getAttacksPinned(Square[][] board) {
        HashMap<MovePair,ArrayList<MovePair>> validPawnMoves = new HashMap<>();
        ChessBoard.addUnified(validPawnMoves,board[currentlyOn.row][currentlyOn.col],currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col+1, true, true, isWhite, true, board);
        if (currentlyOn.row == (isWhite ? 3 : 4)) {
            if (currentlyOn.col==0) {
                enPassant(board, validPawnMoves,1);
            } else if (currentlyOn.col>0 && currentlyOn.col < 7) {
                enPassant(board, validPawnMoves,1);
                enPassant(board, validPawnMoves,-1);
            } else {
                enPassant(board, validPawnMoves,1);
            }
        }
        ChessBoard.addUnified(validPawnMoves,board[currentlyOn.row][currentlyOn.col],currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col-1, true, true, isWhite, true, board);
        return validPawnMoves;
    }

    /** LEEEVVVV HELLPPPPP
     * @param board
     * @param validPawnMoves
     * @param colDel
     */
    private void enPassant(Square[][] board,HashMap<MovePair, ArrayList<MovePair>> validPawnMoves, int colDel) {
        if (board[currentlyOn.row][currentlyOn.col+colDel].getOccupied() && board[currentlyOn.row][currentlyOn.col+colDel].getPiece() instanceof Pawn
                && board[currentlyOn.row][currentlyOn.col+colDel].getPiece().justMadeFirstMove) {
            MovePair m1 = new MovePair(currentlyOn, board[currentlyOn.row][currentlyOn.col+colDel]);
            MovePair m2 = new MovePair(board[currentlyOn.row][currentlyOn.col+colDel], board[currentlyOn.row][currentlyOn.col+colDel]);
            MovePair mRepresentative = new MovePair(currentlyOn, board[currentlyOn.row][currentlyOn.col+colDel]);
            validPawnMoves.put(mRepresentative, new ArrayList<>(Arrays.asList(m1,m2)));
        }
    }
    private void enPassant(HashMap<MovePair, ArrayList<MovePair>> validPawnMoves, int colDel) {
        enPassant(ChessBoard.getBoard,validPawnMoves,colDel);
    }

}
