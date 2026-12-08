import java.util.ArrayList;
import java.util.HashMap;

abstract public class Piece {
    Square currentlyOn;
    boolean isWhite;
    boolean hasMoved;
    public Square[] validMoves;
    public String type;

    public abstract HashMap<MovePair,ArrayList<MovePair>> getValidMoves();

    public abstract HashMap<MovePair,ArrayList<MovePair>> getValidCaptures();

    public abstract ArrayList<Square> getValidNextTurnCaptures();
//        return new ArrayList<Square>(); // TODO: just use the movement methods but only the exact squares that would
//                                        // break the loop~
//    }

    public Piece(Square startingSquare, boolean isWhite) {
        currentlyOn = startingSquare;
        this.isWhite = isWhite;
        startingSquare.setPiece(this);
        hasMoved = false;
    }

    public void moveTo(Square other) {
        if (other == null || other == currentlyOn) {
            return;
        }
        if (other.getOccupied() && other.getPiece().isWhite == isWhite) {
            return;
        }
        if (other.getOccupied()) {
            other.getPiece().currentlyOn = null;
        }
        currentlyOn.setPiece(null);
        currentlyOn = other;
        other.setPiece(this);
        hasMoved = true;
    }

    public ArrayList<Square> getHorizontalLine() {
        ArrayList<Square> squares = new ArrayList<Square>();
        for (int i = currentlyOn.row - 1; i >= 0; i--) {
            if (ChessBoard.getSquareOccupied(i, currentlyOn.col))
                break;
            squares.add(ChessBoard.getSquare(i, currentlyOn.col));
        }
        for (int i = currentlyOn.row + 1; i < 8; i++) {
            if (ChessBoard.getSquareOccupied(i, currentlyOn.col))
                break;
            squares.add(ChessBoard.getSquare(i, currentlyOn.col));

        }
        return squares;
    }
    public ArrayList<Square> getHorizontalLineWithExtra() {
        ArrayList<Square> squares = new ArrayList<Square>();
        for (int i = currentlyOn.row - 1; i >= 0; i--) {
            squares.add(ChessBoard.getSquare(i, currentlyOn.col));
            if (ChessBoard.getSquareOccupied(i, currentlyOn.col))
                break;
        }
        for (int i = currentlyOn.row + 1; i < 8; i++) {
            squares.add(ChessBoard.getSquare(i, currentlyOn.col));
            if (ChessBoard.getSquareOccupied(i, currentlyOn.col))
                break;

        }
        return squares;
    }

    public ArrayList<Square> getHorizontalCaptures() {
        ArrayList<Square> captures = new ArrayList<Square>();
        captures.addAll(getCaptureLine(-1, 0));
        captures.addAll(getCaptureLine(1, 0));
        return captures;
    }

    public ArrayList<Square> getVerticalLine() {
        ArrayList<Square> squares = new ArrayList<Square>();
        for (int i = currentlyOn.col - 1; i >= 0; i--) {
            if (ChessBoard.getSquareOccupied(currentlyOn.row, i)) {
                //System.out.println(ChessBoard.getSquare(i, currentlyOn.x).getPiece());
                break;
            }
            squares.add(ChessBoard.getSquare(currentlyOn.row, i));
        }
        for (int i = currentlyOn.col + 1; i < 8; i++) {
            if (ChessBoard.getSquareOccupied(currentlyOn.row, i)) {
                //System.out.println(ChessBoard.getSquare(i, currentlyOn.x).getPiece());
                break;
            }
            squares.add(ChessBoard.getSquare(currentlyOn.row, i));
        }
        return squares;
    }
    public ArrayList<Square> getVerticalLineWithExtra() {
        ArrayList<Square> squares = new ArrayList<Square>();
        for (int i = currentlyOn.col - 1; i >= 0; i--) {
            squares.add(ChessBoard.getSquare(currentlyOn.row, i));
            if (ChessBoard.getSquareOccupied(currentlyOn.row, i)) {
                //System.out.println(ChessBoard.getSquare(i, currentlyOn.x).getPiece());
                break;
            }
        }
        for (int i = currentlyOn.col + 1; i < 8; i++) {
            squares.add(ChessBoard.getSquare(currentlyOn.row, i));
            if (ChessBoard.getSquareOccupied(currentlyOn.row, i)) {
                //System.out.println(ChessBoard.getSquare(i, currentlyOn.x).getPiece());
                break;
            }
        }
        return squares;
    }

    public ArrayList<Square> getVerticalCaptures() {
        ArrayList<Square> captures = new ArrayList<Square>();
        captures.addAll(getCaptureLine(0, -1));
        captures.addAll(getCaptureLine(0, 1));
        return captures;
    }


    public ArrayList<Square> getDiagonalLines() {
        ArrayList<Square> squares = new ArrayList<Square>();
        squares.addAll(getLine(-1, -1));
        squares.addAll(getLine(-1, 1));
        squares.addAll(getLine(1, -1));
        squares.addAll(getLine(1, 1));
        return squares;
    }
    public ArrayList<Square> getDiagonalLinesWithExtra() {
        ArrayList<Square> squares = new ArrayList<Square>();
        squares.addAll(getLineWithExtra(-1, -1));
        squares.addAll(getLineWithExtra(-1, 1));
        squares.addAll(getLineWithExtra(1, -1));
        squares.addAll(getLineWithExtra(1, 1));
        return squares;
    }

    public ArrayList<Square> getDiagonalCaptures() {
        ArrayList<Square> captures = new ArrayList<Square>();
        captures.addAll(getCaptureLine(-1, -1));
        captures.addAll(getCaptureLine(-1, 1));
        captures.addAll(getCaptureLine(1, -1));
        captures.addAll(getCaptureLine(1, 1));
        return captures;
    }



    private ArrayList<Square> getLine(int dx, int dy) {
        ArrayList<Square> squares = new ArrayList<Square>();
        int x = currentlyOn.row + dx;
        int y = currentlyOn.col + dy;
        while (x >= 0 && x < 8 && y >= 0 && y < 8) {
            Square square = ChessBoard.getSquare(x, y);
            if (square.getOccupied()) {
                break;
            }
            squares.add(square);
            x += dx;
            y += dy;
        }
        return squares;
    }
    private ArrayList<Square> getLineWithExtra(int dx, int dy) {
        ArrayList<Square> squares = new ArrayList<Square>();
        int x = currentlyOn.row + dx;
        int y = currentlyOn.col + dy;
        while (x >= 0 && x < 8 && y >= 0 && y < 8) {
            Square square = ChessBoard.getSquare(x, y);
            squares.add(square);
            if (square.getOccupied()) {
                break;
            }
            x += dx;
            y += dy;
        }
        return squares;
    }

    private ArrayList<Square> getCaptureLine(int dx, int dy) {
        ArrayList<Square> captures = new ArrayList<Square>();
        int x = currentlyOn.row + dx;
        int y = currentlyOn.col + dy;
        while (x >= 0 && x < 8 && y >= 0 && y < 8) {
            Square square = ChessBoard.getSquare(x, y);
            if (square.getOccupied()) {
                if (square.getPiece().isWhite != isWhite) {
                    captures.add(square);
                }
                break;
            }
            x += dx;
            y += dy;
        }
        return captures;
    }
    public ArrayList<Square> getUninterruptedLine(int dRow, int dCol) {
        ArrayList<Square> squares = new ArrayList<Square>();
        int x = currentlyOn.row + dRow;
        int y = currentlyOn.col + dCol;
        while (x >= 0 && x < 8 && y >= 0 && y < 8) {
            squares.add(ChessBoard.getSquare(x,y));
            x += dRow;
            y += dCol;
        }
        return squares;
    }

    public String getType() {
        System.out.println(type);
        return type;
    }
}