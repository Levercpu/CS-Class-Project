import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;


/**
 * Represents a pawn chess piece.
 */
public class Pawn extends Piece {
    /** Creates a new Pawn with various parameters
     * @param startingSquare The square to place the Pawn on
     * @param isWhite True if the Pawn is a white piece and false otherwise
     */
    public Pawn(Square startingSquare, boolean isWhite) {
        super(startingSquare, isWhite);
        type = "P";
    }

    /**
     * Creates a pawn while preserving information about how it move.
     *
     * @param sq the pawn's square
     * @param isWhite whether the pawn belongs to White
     * @param hasMoved whether the pawn has moved
     * @param justMadeFirstMove whether the pawn just made its first move
     */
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
        HashMap<MovePair, ArrayList<MovePair>> validPawnMoves = new HashMap<>();
        int nextRow = currentlyOn.row + (isWhite ? -1 : 1);
        if (nextRow < 0 || nextRow >= 8) {
            return validPawnMoves;
        }
        ChessBoard.addUnified(validPawnMoves, currentlyOn, nextRow, currentlyOn.col, false, true, isWhite, false);
        if (!hasMoved && !ChessBoard.getSquareOccupied(nextRow, currentlyOn.col)) {
            ChessBoard.addUnified(validPawnMoves, currentlyOn, currentlyOn.row + (isWhite ? -2 : 2),
                    currentlyOn.col, false, true, isWhite, false);
        }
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
        ChessBoard.addUnified(validPawnMoves,board[currentlyOn.row][currentlyOn.col],currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col-1, true, true, isWhite, true, board);
        return validPawnMoves;
    }

    /** Checks if en passant is possible on a board and appends it to valid pawn moves. It does this by checking if an adjacent push of opposite color has just moved,
     * if its landing isnt occupied.
     * @param board the board upon which you are checking en passant
     * @param validPawnMoves the hashmap you are appending it to
     * @param colDelta the column delta (if you are looking for en passant to left or right)
     */
    private void enPassant(Square[][] board, HashMap<MovePair, ArrayList<MovePair>> validPawnMoves, int colDelta) {
        int targetCol = currentlyOn.col + colDelta;
        int targetRow = currentlyOn.row + (isWhite ? -1 : 1);
        if (targetCol < 0 || targetCol >= 8 || targetRow < 0 || targetRow >= 8) {
            return;
        }

        Square adjacent = board[currentlyOn.row][targetCol];
        Square landing = board[targetRow][targetCol];

        if (adjacent.getOccupied()
                && adjacent.getPiece() instanceof Pawn enemyPawn
                && enemyPawn.isWhite != isWhite
                && enemyPawn.justMadeFirstMove
                && !landing.getOccupied()) {
            MovePair epMove = new MovePair(board[currentlyOn.row][currentlyOn.col], landing);
            ArrayList<MovePair> moveList = new ArrayList<>();
            moveList.add(epMove);
            if (moveViableHash(moveList)) {
                validPawnMoves.put(epMove, moveList);
            }
        }
    }
    /**
     * Checks for en passant using the live board.
     *
     * @param validPawnMoves the move map to update
     * @param colDel the adjacent column offset
     */
    private void enPassant(HashMap<MovePair, ArrayList<MovePair>> validPawnMoves, int colDel) {
        enPassant(ChessBoard.getBoard,validPawnMoves,colDel);
    }

}
