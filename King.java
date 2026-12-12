import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class King extends Piece {
    public King(Square startingSquare, boolean isWhite) {
        super(startingSquare, isWhite);
        type = "K";
    }

    @Override
    public Piece copyPiece(Square sq) {
        return new King(sq, isWhite);
    }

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
                moves.add(new MovePair(currentlyOn,ChessBoard.getSquare(row,rookSquare.col == 7 ? 6 : 2)));
                moves.add(new MovePair(rookSquare.getPiece().currentlyOn, ChessBoard.getSquare(row,rookSquare.col == 7 ? 5 : 3)));
                input.put(new MovePair(currentlyOn,ChessBoard.getSquare(row,rookSquare.col == 7 ? 6 : 2)),moves);
            }
        }
    }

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
