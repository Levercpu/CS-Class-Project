import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class King extends Piece {
    /** Creates a new King with various parameters
     * @param startingSquare The square to place the King on
     * @param isWhite True if the King is a white piece and false otherwise
     */
    public King(Square startingSquare, boolean isWhite) {
        super(startingSquare, isWhite);
        type = "K";
    }
    /** Creates a new King piece functionally identical to this one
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
        for (int rowDelta = currentlyOn.row > 0 ? -1 : 0; rowDelta <= (currentlyOn.row < 7 ? 1 : 0); rowDelta++) {
            for (int colDelta = currentlyOn.col > 0 ? -1 : 0; colDelta <= (currentlyOn.col < 7 ? 1 : 0); colDelta++) {
                ChessBoard.addUnified(kingMoves,currentlyOn,currentlyOn.row + rowDelta, currentlyOn.col + colDelta, false, false, isWhite, false);
            }
        }
        if (!hasMoved) {
            int row = isWhite ? 7 : 0;
            Square rook1 = ChessBoard.getSquare(row, 0);
            Square rook2 = ChessBoard.getSquare(row, 7);
            castlingHelp(kingMoves, rook1, row);
            castlingHelp(kingMoves, rook2, row);
        }
        return kingMoves;
    }

    /** LEEEVVVV HELPPPPPPPPPPP
     * @param input
     * @param rookSquare
     * @param row
     */
    public void castlingHelp(HashMap<MovePair,ArrayList<MovePair>> input, Square rookSquare, int row) {
        if (rookSquare.getPiece()!=null && rookSquare.getPiece() instanceof Rook && !rookSquare.getPiece().hasMoved) {
            boolean canCastle = true;
            List<Square> debug = rookSquare.getPiece().getVerticalLineWithExtra().keySet().stream().map(m->m.to).toList();
            for (Square s: debug) {
                if (ChessBoard.isAttackedOrWillBe(s,isWhite)|| (s.getOccupied() && !(s.getPiece() instanceof King))) {
                    canCastle = false;
                }
            }
            if (canCastle) {
                ArrayList<MovePair> moves = new ArrayList<>();
                moves.add(new MovePair(currentlyOn,ChessBoard.getSquare(row,2)));
                moves.add(new MovePair(rookSquare.getPiece().currentlyOn, ChessBoard.getSquare(row,3)));
                input.put(new MovePair(currentlyOn,ChessBoard.getSquare(row,2)),moves);
            }
        }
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
