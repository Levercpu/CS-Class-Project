import java.util.ArrayList;

public class King extends Piece {
    public King(Square startingSquare, boolean isWhite) {
        super(startingSquare, isWhite);
        type = "K";
    }

    public ArrayList<Square> getValidMoves() {
        ArrayList<Square> kingMoves = new ArrayList<Square>();
        for (int rowDelta = currentlyOn.row > 0 ? -1 : 0; rowDelta <= (currentlyOn.row < 7 ? 1 : 0); rowDelta++) {
            for (int colDelta = currentlyOn.col > 0 ? -1 : 0; colDelta <= (currentlyOn.col < 7 ? 1 : 0); colDelta++) {
                ChessBoard.addIfValid(kingMoves,currentlyOn.row + rowDelta, currentlyOn.col + colDelta, false, false, isWhite);
            }
        }
        if (!hasMoved) {
            int row = isWhite ? 7 : 0;
            Square rook1 = ChessBoard.getSquare(row, 0);
            Square rook2 = ChessBoard.getSquare(row, 7);
            if (!rook1.getPiece().hasMoved) {
                boolean canCastle = true;
                for (Square s: rook1.getPiece().getHorizontalLineWithExtra()) {
                    if (ChessBoard.isAttackedOrWillBe(s,isWhite)) {
                        canCastle = false;
                    }
                }
                if (canCastle)
                    kingMoves.add(ChessBoard.getSquare(row,2));
            }
            if (!rook2.getPiece().hasMoved) {
                boolean canCastle = true;
                for (Square s: rook2.getPiece().getHorizontalLineWithExtra()) {
                    if (ChessBoard.isAttackedOrWillBe(s,isWhite)) {
                        canCastle = false;
                    }
                }
                if (canCastle)
                    kingMoves.add(ChessBoard.getSquare(row,6));
            }
        }
        return kingMoves;
    }

    @Override
    public ArrayList<Square> getValidCaptures() {
        ArrayList<Square> kingMoves = new ArrayList<Square>();
        for (int rowDelta = -1; rowDelta <= 1; rowDelta++) {
            for (int colDelta = -1; colDelta <= 1; colDelta++) {
                ChessBoard.addIfValid(kingMoves,currentlyOn.row + rowDelta, currentlyOn.col + colDelta, true, false, isWhite);
            }
        }
        return kingMoves;
    }

    @Override
    public ArrayList<Square> getValidNextTurnCaptures() {
        ArrayList<Square> kingMoves = new ArrayList<Square>();
        for (int rowDelta = -1; rowDelta <= 1; rowDelta++) {
            for (int colDelta = -1; colDelta <= 1; colDelta++) {
                ChessBoard.addIfValid(kingMoves,currentlyOn.row + rowDelta, currentlyOn.col + colDelta, false, true, isWhite);
                ChessBoard.addIfValid(kingMoves,currentlyOn.row + rowDelta, currentlyOn.col + colDelta, true, true, isWhite);
                ChessBoard.addIfValid(kingMoves,currentlyOn.row + rowDelta, currentlyOn.col + colDelta, true, true, !isWhite);
            }
        }
        return kingMoves;
    }
}
