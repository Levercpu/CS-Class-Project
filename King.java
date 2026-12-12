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
            for (int c = currentlyOn.col - 1; c >= 0; c--) {
                Piece p = ChessBoard.getSquare(row, c).getPiece();
                if (p instanceof Rook) {
                    castlingHelp(kingMoves, ChessBoard.getSquare(row, c), row);
                    break;
                }
            }
            for (int c = currentlyOn.col + 1; c < 8; c++) {
                Piece p = ChessBoard.getSquare(row, c).getPiece();
                if (p instanceof Rook) {
                    castlingHelp(kingMoves, ChessBoard.getSquare(row, c), row);
                    break;
                }
            }
        }
        return kingMoves;
    }
    public void castlingHelp(HashMap<MovePair,ArrayList<MovePair>> input, Square rookSquare, int row) {
        if (rookSquare == null || !rookSquare.getOccupied()) return;
        Piece rook = rookSquare.getPiece();
        if (!(rook instanceof Rook) || rook.isWhite != isWhite || rook.hasMoved) return;

        boolean kingside = rookSquare.col > currentlyOn.col;
        int kingTargetCol = kingside ? 6 : 2;
        int rookTargetCol = kingside ? 5 : 3;

        int minClear = Math.min(Math.min(currentlyOn.col, kingTargetCol), Math.min(rookSquare.col, rookTargetCol));
        int maxClear = Math.max(Math.max(currentlyOn.col, kingTargetCol), Math.max(rookSquare.col, rookTargetCol));
        for (int c = minClear; c <= maxClear; c++) {
            Square sq = ChessBoard.getSquare(row, c);
            if (sq.getOccupied() && sq.getPiece() != this && sq.getPiece() != rook) {
                return;
            }
        }

        int step = Integer.compare(kingTargetCol, currentlyOn.col);
        for (int c = currentlyOn.col; ; c += step) {
            if (ChessBoard.isAttacked(ChessBoard.getSquare(row, c), isWhite)) {
                return;
            }
            if (c == kingTargetCol) break;
        }

        ArrayList<MovePair> moves = new ArrayList<>();
        MovePair kingMove = new MovePair(currentlyOn, ChessBoard.getSquare(row, kingTargetCol));
        MovePair rookMove = new MovePair(rookSquare, ChessBoard.getSquare(row, rookTargetCol));
        moves.add(kingMove);
        moves.add(rookMove);
        input.put(kingMove, moves);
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
