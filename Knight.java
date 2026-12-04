import java.util.ArrayList;

public class Knight extends  Piece{
    public Knight(Square startingSquare, boolean isWhite) {
        super(startingSquare, isWhite);
        type = "N";
    }

    @Override
    public ArrayList<Square> getValidMoves() {
        ArrayList<Square> returnArray = new ArrayList<>();
        if (currentlyOn.row < 6 && currentlyOn.col < 7 && !ChessBoard.getSquareOccupied(currentlyOn.row+2, currentlyOn.col+1)) {
            returnArray.add(ChessBoard.getSquare(currentlyOn.row+2, currentlyOn.col+1));
        }
        if (currentlyOn.row < 7 && currentlyOn.col < 6 && !ChessBoard.getSquareOccupied(currentlyOn.row+1, currentlyOn.col+2) ) {
            returnArray.add(ChessBoard.getSquare(currentlyOn.row+1, currentlyOn.col+2));
        }
        if (currentlyOn.row > 1 && currentlyOn.col < 7 && !ChessBoard.getSquareOccupied(currentlyOn.row-2, currentlyOn.col+1)) {
            returnArray.add(ChessBoard.getSquare(currentlyOn.row-2, currentlyOn.col+1));
        }
        if (currentlyOn.row > 0 && currentlyOn.col < 6 && !ChessBoard.getSquareOccupied(currentlyOn.row-1, currentlyOn.col+2)) {
            returnArray.add(ChessBoard.getSquare(currentlyOn.row-1, currentlyOn.col+2));
        }
        if (currentlyOn.row < 6 && currentlyOn.col > 0 && !ChessBoard.getSquareOccupied(currentlyOn.row+2, currentlyOn.col-1)) {
            returnArray.add(ChessBoard.getSquare(currentlyOn.row+2, currentlyOn.col-1));
        }
        if (currentlyOn.row < 7 && currentlyOn.col > 1 && !ChessBoard.getSquareOccupied(currentlyOn.row+1, currentlyOn.col-2)) {
            returnArray.add(ChessBoard.getSquare(currentlyOn.row+1, currentlyOn.col-2));
        }
        if (currentlyOn.row > 1 && currentlyOn.col > 0 && !ChessBoard.getSquareOccupied(currentlyOn.row-2, currentlyOn.col-1)) {
            returnArray.add(ChessBoard.getSquare(currentlyOn.row-2, currentlyOn.col-1));
        }
        if (currentlyOn.row > 0 && currentlyOn.col > 1 && !ChessBoard.getSquareOccupied(currentlyOn.row-1, currentlyOn.col-2)) {
            returnArray.add(ChessBoard.getSquare(currentlyOn.row-1, currentlyOn.col-2));
        }
        return returnArray;
    }
    @Override
    public ArrayList<Square> getValidCaptures() {
        ArrayList<Square> returnArray = new ArrayList<>();
        if (currentlyOn.row < 6 && currentlyOn.col < 7 && ChessBoard.getSquareOccupied(currentlyOn.row+2, currentlyOn.col+1)
                && ChessBoard.getSquare(currentlyOn.row+2, currentlyOn.col+1).getPiece().isWhite != currentlyOn.getPiece().isWhite) {
            returnArray.add(ChessBoard.getSquare(currentlyOn.row+2, currentlyOn.col+1));
        }
        if (currentlyOn.row < 7 && currentlyOn.col < 6 && ChessBoard.getSquareOccupied(currentlyOn.row+1, currentlyOn.col+2)
                && ChessBoard.getSquare(currentlyOn.row+1, currentlyOn.col+2).getPiece().isWhite != currentlyOn.getPiece().isWhite) {
            returnArray.add(ChessBoard.getSquare(currentlyOn.row+1, currentlyOn.col+2));
        }
        if (currentlyOn.row > 1 && currentlyOn.col < 7 && ChessBoard.getSquareOccupied(currentlyOn.row-2, currentlyOn.col+1)
                && ChessBoard.getSquare(currentlyOn.row-2, currentlyOn.col+1).getPiece().isWhite != currentlyOn.getPiece().isWhite) {
            returnArray.add(ChessBoard.getSquare(currentlyOn.row-2, currentlyOn.col+1));
        }
        if (currentlyOn.row > 0 && currentlyOn.col < 6 && ChessBoard.getSquareOccupied(currentlyOn.row-1, currentlyOn.col+2)
                && ChessBoard.getSquare(currentlyOn.row-1, currentlyOn.col+2).getPiece().isWhite != currentlyOn.getPiece().isWhite) {
            returnArray.add(ChessBoard.getSquare(currentlyOn.row-1, currentlyOn.col+2));
        }
        if (currentlyOn.row < 6 && currentlyOn.col > 0 && ChessBoard.getSquareOccupied(currentlyOn.row+2, currentlyOn.col-1)
                && ChessBoard.getSquare(currentlyOn.row+2, currentlyOn.col-1).getPiece().isWhite != currentlyOn.getPiece().isWhite) {
            returnArray.add(ChessBoard.getSquare(currentlyOn.row+2, currentlyOn.col-1));
        }
        if (currentlyOn.row < 7 && currentlyOn.col > 1 && ChessBoard.getSquareOccupied(currentlyOn.row+1, currentlyOn.col-2)
                && ChessBoard.getSquare(currentlyOn.row+1, currentlyOn.col-2).getPiece().isWhite != currentlyOn.getPiece().isWhite) {
            returnArray.add(ChessBoard.getSquare(currentlyOn.row+1, currentlyOn.col-2));
        }
        if (currentlyOn.row > 1 && currentlyOn.col > 0 && ChessBoard.getSquareOccupied(currentlyOn.row-2, currentlyOn.col-1)
                && ChessBoard.getSquare(currentlyOn.row-2, currentlyOn.col-1).getPiece().isWhite != currentlyOn.getPiece().isWhite) {
            returnArray.add(ChessBoard.getSquare(currentlyOn.row-2, currentlyOn.col-1));
        }
        if (currentlyOn.row > 0 && currentlyOn.col > 1 && ChessBoard.getSquareOccupied(currentlyOn.row-1, currentlyOn.col-2)
                && ChessBoard.getSquare(currentlyOn.row-1, currentlyOn.col-2).getPiece().isWhite != currentlyOn.getPiece().isWhite) {
            returnArray.add(ChessBoard.getSquare(currentlyOn.row-1, currentlyOn.col-2));
        }
        return returnArray;
    }
}
