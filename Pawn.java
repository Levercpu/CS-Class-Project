import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;


public class Pawn extends Piece {
    public Pawn(Square startingSquare, boolean isWhite) {
        super(startingSquare, isWhite);
        type = "P";
    }

    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidMoves() {
        HashMap<MovePair,ArrayList<MovePair>> validPawnMoves = new HashMap<>();
        ChessBoard.addIfValid(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col, false, true, isWhite);
        if (!hasMoved && !ChessBoard.getSquareOccupied(currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col))
            ChessBoard.addIfValid(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -2 : 2), currentlyOn.col, false, true, isWhite);
        return validPawnMoves;

    }
    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidCaptures() {
        HashMap<MovePair,ArrayList<MovePair>> validPawnMoves = new HashMap<>();
        ChessBoard.addIfValid(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col+1, true, true, isWhite);
        if (currentlyOn.row == (isWhite ? 3 : 4)) {
            if (currentlyOn.col==0) {
                if (ChessBoard.getSquareOccupied(currentlyOn.row, currentlyOn.col+1) && ChessBoard.getSquare(currentlyOn.row, currentlyOn.col+1).getPiece() instanceof Pawn
                && ChessBoard.getSquare(currentlyOn.row, currentlyOn.col+1).getPiece().justMadeFirstMove) {
                    MovePair m1 = new MovePair(currentlyOn, ChessBoard.getSquare(currentlyOn.row, currentlyOn.col+1));
                    MovePair m2 = new MovePair(ChessBoard.getSquare(currentlyOn.row, currentlyOn.col+1), ChessBoard.getSquare(currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col+1));
                    MovePair mRepresentative = new MovePair(currentlyOn, ChessBoard.getSquare(currentlyOn.row+ (isWhite ? -1 : 1), currentlyOn.col+1));
                    validPawnMoves.put(mRepresentative, new ArrayList<>(Arrays.asList(m1,m2)));
                }
            } else if (currentlyOn.col>0 && currentlyOn.col < 7) {
                if (ChessBoard.getSquareOccupied(currentlyOn.row, currentlyOn.col+1) && ChessBoard.getSquare(currentlyOn.row, currentlyOn.col+1).getPiece() instanceof Pawn
                        && ChessBoard.getSquare(currentlyOn.row, currentlyOn.col+1).getPiece().justMadeFirstMove) {
                    MovePair m1 = new MovePair(currentlyOn, ChessBoard.getSquare(currentlyOn.row, currentlyOn.col+1));
                    MovePair m2 = new MovePair(ChessBoard.getSquare(currentlyOn.row, currentlyOn.col+1), ChessBoard.getSquare(currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col+1));
                    MovePair mRepresentative = new MovePair(currentlyOn, ChessBoard.getSquare(currentlyOn.row+ (isWhite ? -1 : 1), currentlyOn.col+1));
                    validPawnMoves.put(mRepresentative, new ArrayList<>(Arrays.asList(m1,m2)));
                }
                if (ChessBoard.getSquareOccupied(currentlyOn.row, currentlyOn.col-1) && ChessBoard.getSquare(currentlyOn.row, currentlyOn.col-1).getPiece() instanceof Pawn
                        && ChessBoard.getSquare(currentlyOn.row, currentlyOn.col-1).getPiece().justMadeFirstMove) {
                    MovePair m1 = new MovePair(currentlyOn, ChessBoard.getSquare(currentlyOn.row, currentlyOn.col-1));
                    MovePair m2 = new MovePair(ChessBoard.getSquare(currentlyOn.row, currentlyOn.col-1), ChessBoard.getSquare(currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col-1));
                    MovePair mRepresentative = new MovePair(currentlyOn, ChessBoard.getSquare(currentlyOn.row+ (isWhite ? -1 : 1), currentlyOn.col-1));
                    validPawnMoves.put(mRepresentative, new ArrayList<>(Arrays.asList(m1,m2)));
                }
            } else {
                if (ChessBoard.getSquareOccupied(currentlyOn.row, currentlyOn.col-1) && ChessBoard.getSquare(currentlyOn.row, currentlyOn.col-1).getPiece() instanceof Pawn
                        && ChessBoard.getSquare(currentlyOn.row, currentlyOn.col-1).getPiece().justMadeFirstMove) {
                    MovePair m1 = new MovePair(currentlyOn, ChessBoard.getSquare(currentlyOn.row, currentlyOn.col-1));
                    MovePair m2 = new MovePair(ChessBoard.getSquare(currentlyOn.row, currentlyOn.col-1), ChessBoard.getSquare(currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col-1));
                    MovePair mRepresentative = new MovePair(currentlyOn, ChessBoard.getSquare(currentlyOn.row+ (isWhite ? -1 : 1), currentlyOn.col-1));
                    validPawnMoves.put(mRepresentative, new ArrayList<>(Arrays.asList(m1,m2)));
                }
            }
        }
        ChessBoard.addIfValid(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col-1, true, true, isWhite);
        return validPawnMoves;
    }
    @Override
    public HashMap<MovePair,ArrayList<MovePair>> getValidNextTurnCaptures() {
        HashMap<MovePair,ArrayList<MovePair>> validPawnMoves = new HashMap<>();
        ChessBoard.addIfValid(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col+1, true, true, isWhite);
        ChessBoard.addIfValid(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col-1, true, true, isWhite);
        ChessBoard.addIfValid(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col+1, true, true, !isWhite);
        ChessBoard.addIfValid(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col-1, true, true, !isWhite);
        ChessBoard.addIfValid(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col+1, false, true, isWhite);
        ChessBoard.addIfValid(validPawnMoves,currentlyOn,currentlyOn.row + (isWhite ? -1 : 1), currentlyOn.col-1, false, true, isWhite);
        return validPawnMoves;
    }

}
