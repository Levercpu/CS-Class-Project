import java.util.ArrayList;

public class Knight extends Piece{
    public Knight(Square startingSquare, boolean isWhite) {
        super(startingSquare, isWhite);
        type = "N";
    }

    @Override
    public ArrayList<Square> getValidMoves() {
        ArrayList<Square> returnArray = new ArrayList<>();

        ChessBoard.isValidSquareCoords(currentlyOn.row + 2, currentlyOn.col + 1, false, isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row + 1, currentlyOn.col + 2, false, isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row - 2, currentlyOn.col + 1, false, isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row - 1, currentlyOn.col + 2, false, isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row + 2, currentlyOn.col - 1, false, isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row + 1, currentlyOn.col - 2, false, isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row - 2, currentlyOn.col - 1, false, isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row - 1, currentlyOn.col - 2, false, isWhite);
        return returnArray;
    }
    @Override
    public ArrayList<Square> getValidCaptures() {
        ArrayList<Square> returnArray = new ArrayList<>();
        ChessBoard.isValidSquareCoords(currentlyOn.row + 2, currentlyOn.col + 1, true,  isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row + 1, currentlyOn.col + 2, true,  isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row - 2, currentlyOn.col + 1, true, isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row - 1, currentlyOn.col + 2, true, isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row + 2, currentlyOn.col - 1, true, isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row + 1, currentlyOn.col - 2, true, isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row - 2, currentlyOn.col - 1, true, isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row - 1, currentlyOn.col - 2, true, isWhite);
        return returnArray;
    }

    @Override
    public ArrayList<Square> getValidAttacksPinned() {
        ArrayList<Square> returnArray = new ArrayList<Square>();
    }

    @Override
    public ArrayList<Square> getValidNextTurnCaptures() {
        ArrayList<Square> returnArray = new ArrayList<>();
        ChessBoard.isValidSquareCoords(currentlyOn.row + 2, currentlyOn.col + 1, true, isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row + 1, currentlyOn.col + 2, true, isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row - 2, currentlyOn.col + 1, true, isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row - 1, currentlyOn.col + 2, true, isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row + 2, currentlyOn.col - 1, true, isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row + 1, currentlyOn.col - 2, true, isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row - 2, currentlyOn.col - 1, true, isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row - 1, currentlyOn.col - 2, true, isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row + 2, currentlyOn.col + 1, true, !isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row + 1, currentlyOn.col + 2, true, !isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row - 2, currentlyOn.col + 1, true, !isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row - 1, currentlyOn.col + 2, true, !isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row + 2, currentlyOn.col - 1, true, !isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row + 1, currentlyOn.col - 2, true, !isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row - 2, currentlyOn.col - 1, true, !isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row - 1, currentlyOn.col - 2, true, !isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row + 2, currentlyOn.col + 1, false, isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row + 1, currentlyOn.col + 2, false, isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row - 2, currentlyOn.col + 1, false, isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row - 1, currentlyOn.col + 2, false, isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row + 2, currentlyOn.col - 1, false, isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row + 1, currentlyOn.col - 2, false, isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row - 2, currentlyOn.col - 1, false, isWhite);
        ChessBoard.isValidSquareCoords(currentlyOn.row - 1, currentlyOn.col - 2, false, isWhite);
        return returnArray;
    }
}
