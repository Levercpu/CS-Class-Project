import java.util.ArrayList;
import java.util.HashMap;

/**
 * Represents a king chess piece.
 */
public class King extends Piece {
    /** Creates a new King with parameters
     * @param startingSquare The square to place the King on
     * @param isWhite True if the King is a white piece and false otherwise
     */
    public King(Square startingSquare, boolean isWhite) {
        super(startingSquare, isWhite);
        type = "K";
    }
    /** Creates a new King piece functionally identical to the piece.
     * @param sq The square that gives an associated positioning of the cloned piece (the piece is placed on a clone of sq that has identical instance variables)
     * @return The new King piece functionally identical in terms of instance variables
     */
    @Override
    public Piece copyPiece(Square sq) {
        return new King(sq, isWhite);
    }
    /** Gets the current ways this piece can legally move
     * @return A HashMap that links each possible move to the list of individual piece moves to execute the move (just the move in all cases except for castling, which needs two moves)
     */
    public HashMap<MovePair,ArrayList<MovePair>> getValidMoves() {
        HashMap<MovePair,ArrayList<MovePair>> kingMoves = new HashMap<>();
        for (int rowDelta = -1; rowDelta <= 1; rowDelta++) {
            for (int colDelta = -1; colDelta <= 1; colDelta++) {
                if (rowDelta == 0 && colDelta == 0) continue;
                ChessBoard.addUnified(kingMoves, currentlyOn,
                        currentlyOn.row + rowDelta, currentlyOn.col + colDelta,
                        false, false, isWhite, false);
            }
        }
        if (!hasMoved) {
            int row = isWhite ? 7 : 0;
            for (int col = currentlyOn.col - 1; col >= 0; col--) {
                Piece piece = ChessBoard.getSquare(row, col).getPiece();
                if (piece instanceof Rook) {
                    castlingHelp(kingMoves, ChessBoard.getSquare(row, col), row);
                    break;
                }
            }
            for (int col = currentlyOn.col + 1; col < 8; col++) {
                Piece piece = ChessBoard.getSquare(row, col).getPiece();
                if (piece instanceof Rook) {
                    castlingHelp(kingMoves, ChessBoard.getSquare(row, col), row);
                    break;
                }
            }
        }
        return kingMoves;
    }

    /** Checks if a king is able to castle and if so puts it on the input hashmap.
     * This is done by checking if the rook is actually present, is a rook, is of same color, and hasnt moved.
     * Then it goes through the squares between them and checks if they are not occupied and if they are not under attack by a black piece,
     * since that would mean that you are unable to castle.
     * @param input the input hashmap
     * @param rookSquare the square the rook is located on (which you are checking if the king can castle with)
     * @param row the row which the king is currently on.
     */
    public void castlingHelp(HashMap<MovePair,ArrayList<MovePair>> input, Square rookSquare, int row) {
        if (rookSquare == null || !rookSquare.getOccupied()) return;
        Piece rook = rookSquare.getPiece();
        if (!(rook instanceof Rook) || rook.isWhite != isWhite || rook.hasMoved) return;

        boolean kingside = rookSquare.col > currentlyOn.col;
        int kingTargetCol = kingside ? 6 : 2;
        int rookTargetCol = kingside ? 5 : 3;

        int minClear = Math.min(Math.min(currentlyOn.col, kingTargetCol), Math.min(rookSquare.col, rookTargetCol));
        int maxClear = Math.max(Math.max(currentlyOn.col, kingTargetCol), Math.max(rookSquare.col, rookTargetCol));
        for (int col = minClear; col <= maxClear; col++) {
            Square sq = ChessBoard.getSquare(row, col);
            if (sq.getOccupied() && sq.getPiece() != this && sq.getPiece() != rook) {
                return;
            }
        }

        int step = Integer.compare(kingTargetCol, currentlyOn.col);
        for (int col = currentlyOn.col; ; col += step) {
            if (ChessBoard.isAttacked(ChessBoard.getSquare(row, col), isWhite)) {
                return;
            }
            if (col == kingTargetCol) break;
        }

        ArrayList<MovePair> moves = new ArrayList<>();
        MovePair kingMove = new MovePair(currentlyOn, ChessBoard.getSquare(row, kingTargetCol));
        MovePair rookMove = new MovePair(rookSquare, ChessBoard.getSquare(row, rookTargetCol));
        moves.add(kingMove);
        moves.add(rookMove);
        input.put(kingMove, moves);
    }
    /** Gets the current ways this piece can legally capture
     * @return A HashMap that links each possible capture to the list of individual piece moves to execute the capture (just one move needed in each ArrayList of the map in this case)
     */
    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidCaptures() {
        HashMap<MovePair,ArrayList<MovePair>> kingMoves = new HashMap<>();
        for (int rowDelta = -1; rowDelta <= 1; rowDelta++) {
            for (int colDelta = -1; colDelta <= 1; colDelta++) {
                ChessBoard.addUnified(kingMoves,currentlyOn,currentlyOn.row + rowDelta, currentlyOn.col + colDelta, true, false, isWhite, false);
            }
        }
        return kingMoves;
    }
    /** Gets the current spaces this piece can legally attack
     * @return A HashMap that links each possible capture to the list of individual piece moves to execute the attack (just one move needed in each ArrayList of the map in this case)
     */
    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidNextTurnCaptures() {
        HashMap<MovePair,ArrayList<MovePair>> kingMoves = new HashMap<>();
        for (int rowDelta = -1; rowDelta <= 1; rowDelta++) {
            for (int colDelta = -1; colDelta <= 1; colDelta++) {
                ChessBoard.addUnified(kingMoves,currentlyOn,currentlyOn.row + rowDelta, currentlyOn.col + colDelta, false, true, isWhite, false);
                ChessBoard.addUnified(kingMoves,currentlyOn,currentlyOn.row + rowDelta, currentlyOn.col + colDelta, true, true, isWhite, false);
                ChessBoard.addUnified(kingMoves,currentlyOn,currentlyOn.row + rowDelta, currentlyOn.col + colDelta, true, true, !isWhite, false);
            }
        }
        return kingMoves;
    }
    /** Gets the current spaces this piece is threatening, regardless of legality (useful for checks)
     * @param board The simulated board over which the squares are tracked
     * @return A HashMap that links each possible threat to the list of individual piece moves to execute the threat (just one move needed in each ArrayList of the map in this case)
     */
    @Override
    public HashMap<MovePair, ArrayList<MovePair>> getAttacksPinned(Square[][] board) {
        HashMap<MovePair,ArrayList<MovePair>> kingMoves = new HashMap<>();
        for (int rowDelta = -1; rowDelta <= 1; rowDelta++) {
            for (int colDelta = -1; colDelta <= 1; colDelta++) {
                ChessBoard.addUnified(kingMoves,currentlyOn,currentlyOn.row + rowDelta, currentlyOn.col + colDelta, true, false, isWhite, true,  board);
            }
        }
        return kingMoves;
    }
}
