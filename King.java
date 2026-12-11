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
                ChessBoard.addIfValid(kingMoves,currentlyOn,currentlyOn.row + rowDelta, currentlyOn.col + colDelta, false, false, isWhite);
            }
        }
        if (!hasMoved) {
            int row = isWhite ? 7 : 0;
            Square rook1 = ChessBoard.getSquare(row, 0);
            Square rook2 = ChessBoard.getSquare(row, 7);
            if (rook1.getPiece()!=null && rook1.getPiece() instanceof Rook && !rook1.getPiece().hasMoved) {
                boolean canCastle = true;
                List<Square> debug = rook1.getPiece().getVerticalLineWithExtra().keySet().stream().map(m->m.to).toList();
                for (Square s: debug) {
                    if (ChessBoard.isAttackedOrWillBe(s,isWhite)|| (s.getOccupied() && !(s.getPiece() instanceof King))) {
                        canCastle = false;
                    }
                }
                if (canCastle) {
                    ArrayList<MovePair> moves = new ArrayList<>();
                    moves.add(new MovePair(currentlyOn,ChessBoard.getSquare(row,2)));
                    moves.add(new MovePair(rook1.getPiece().currentlyOn, ChessBoard.getSquare(row,3)));
                    kingMoves.put(new MovePair(currentlyOn,ChessBoard.getSquare(row,2)),moves);
                }
            }
            if (rook2.getPiece()!=null && rook2.getPiece() instanceof Rook &&!rook2.getPiece().hasMoved) {
                boolean canCastle = true;
                for (Square s: rook2.getPiece().getVerticalLineWithExtra().keySet().stream().map(m->m.to).toList()) {
                    if (ChessBoard.isAttackedOrWillBe(s,isWhite) || (s.getOccupied() && !(s.getPiece() instanceof King))) {
                        canCastle = false;
                    }
                }
                if (canCastle) {
                    ArrayList<MovePair> moves = new ArrayList<>();
                    moves.add(new MovePair(currentlyOn,ChessBoard.getSquare(row,6)));
                    moves.add(new MovePair(rook2.getPiece().currentlyOn,  ChessBoard.getSquare(row,5)));
                    kingMoves.put(new MovePair(currentlyOn,ChessBoard.getSquare(row,6)),moves);
                }
            }
        }
        return kingMoves;
    }

    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidCaptures() {
        HashMap<MovePair,ArrayList<MovePair>> kingMoves = new HashMap<>();
        for (int rowDelta = -1; rowDelta <= 1; rowDelta++) {
            for (int colDelta = -1; colDelta <= 1; colDelta++) {
                ChessBoard.addIfValid(kingMoves,currentlyOn,currentlyOn.row + rowDelta, currentlyOn.col + colDelta, true, false, isWhite);
            }
        }
        return kingMoves;
    }

    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidNextTurnCaptures() {
        HashMap<MovePair,ArrayList<MovePair>> kingMoves = new HashMap<>();
        for (int rowDelta = -1; rowDelta <= 1; rowDelta++) {
            for (int colDelta = -1; colDelta <= 1; colDelta++) {
                ChessBoard.addIfValid(kingMoves,currentlyOn,currentlyOn.row + rowDelta, currentlyOn.col + colDelta, false, true, isWhite);
                ChessBoard.addIfValid(kingMoves,currentlyOn,currentlyOn.row + rowDelta, currentlyOn.col + colDelta, true, true, isWhite);
                ChessBoard.addIfValid(kingMoves,currentlyOn,currentlyOn.row + rowDelta, currentlyOn.col + colDelta, true, true, !isWhite);
            }
        }
        return kingMoves;
    }

    @Override
    public HashMap<MovePair, ArrayList<MovePair>> getAttacksPinned(Square[][] board) {
        HashMap<MovePair,ArrayList<MovePair>> kingMoves = new HashMap<>();
        for (int rowDelta = -1; rowDelta <= 1; rowDelta++) {
            for (int colDelta = -1; colDelta <= 1; colDelta++) {
                ChessBoard.addRegardless(kingMoves,currentlyOn,currentlyOn.row + rowDelta, currentlyOn.col + colDelta, true, false, isWhite, board);
            }
        }
        return kingMoves;
    }
}
