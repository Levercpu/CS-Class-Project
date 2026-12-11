import java.util.ArrayList;

abstract public class Piece {
    Square currentlyOn;
    boolean isWhite;
    boolean hasMoved;
    public Square[] validMoves;
    public String type;

    public abstract ArrayList<Square> getValidMoves();

    public abstract ArrayList<Square> getValidCaptures();
    public abstract ArrayList<Square> getValidAttacksPinned(); // useful because pinned pieces can still kill the king

    //public abstract ArrayList<Square> getValidNextTurnCaptures();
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
            if (moveViable(ChessBoard.getBoard.clone(), ChessBoard.getSquare(i, currentlyOn.col))) {
                squares.add(ChessBoard.getSquare(i, currentlyOn.col));
            }
            ;
        }
        for (int i = currentlyOn.row + 1; i < 8; i++) {
            if (ChessBoard.getSquareOccupied(i, currentlyOn.col))
                break;
            if (moveViable(ChessBoard.getBoard.clone(), ChessBoard.getSquare(i, currentlyOn.col))) {
                squares.add(ChessBoard.getSquare(i, currentlyOn.col));
            }

        }
        return squares;
    }
    /*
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
    */
    public ArrayList<Square> getHorizontalCapturesLegal() {
        ArrayList<Square> captures = new ArrayList<Square>();
        captures.addAll(getCaptureLineLegal(-1, 0));
        captures.addAll(getCaptureLineLegal(1, 0));
        return captures;
    }
    public ArrayList<Square> getHorizontalCapturesIllegal() {
        ArrayList<Square> captures = new ArrayList<Square>();
        captures.addAll(getCaptureLineIllegal(-1, 0));
        captures.addAll(getCaptureLineIllegal(1, 0));
        return captures;
    }


    public ArrayList<Square> getVerticalLine() {
        ArrayList<Square> squares = new ArrayList<Square>();
        for (int i = currentlyOn.col - 1; i >= 0; i--) {
            if (ChessBoard.getSquareOccupied(currentlyOn.row, i)) {
                //System.out.println(ChessBoard.getSquare(i, currentlyOn.x).getPiece());
                break;
            }
            if (moveViable(ChessBoard.getBoard.clone(), ChessBoard.getSquare(currentlyOn.row, i))) {
                squares.add(ChessBoard.getSquare(currentlyOn.row, i));
            }
        }
        for (int i = currentlyOn.col + 1; i < 8; i++) {
            if (ChessBoard.getSquareOccupied(currentlyOn.row, i)) {
                //System.out.println(ChessBoard.getSquare(i, currentlyOn.x).getPiece());
                break;
            }
            if (moveViable(ChessBoard.getBoard.clone(), ChessBoard.getSquare(currentlyOn.row, i))) {
                squares.add(ChessBoard.getSquare(currentlyOn.row, i));
            }
        }
        return squares;
    }
    /*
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
    */
    public ArrayList<Square> getVerticalCapturesLegal() {
        ArrayList<Square> captures = new ArrayList<Square>();
        captures.addAll(getCaptureLineLegal(0, -1));
        captures.addAll(getCaptureLineLegal(0, 1));
        return captures;
    }
    public ArrayList<Square> getVerticalCapturesIllegal() {
        ArrayList<Square> captures = new ArrayList<Square>();
        captures.addAll(getCaptureLineIllegal(0, -1));
        captures.addAll(getCaptureLineIllegal(0, 1));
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
    /*
    public ArrayList<Square> getDiagonalLinesWithExtra() {
        ArrayList<Square> squares = new ArrayList<Square>();
        squares.addAll(getLineWithExtra(-1, -1));
        squares.addAll(getLineWithExtra(-1, 1));
        squares.addAll(getLineWithExtra(1, -1));
        squares.addAll(getLineWithExtra(1, 1));
        return squares;
    }
    */

    public ArrayList<Square> getDiagonalCapturesLegal() {
        ArrayList<Square> captures = new ArrayList<Square>();
        captures.addAll(getCaptureLineLegal(-1, -1));
        captures.addAll(getCaptureLineLegal(-1, 1));
        captures.addAll(getCaptureLineLegal(1, -1));
        captures.addAll(getCaptureLineLegal(1, 1));
        return captures;
    }
    public ArrayList<Square> getDiagonalCapturesIllegal() {
        ArrayList<Square> captures = new ArrayList<Square>();
        captures.addAll(getCaptureLineIllegal(-1, -1));
        captures.addAll(getCaptureLineIllegal(-1, 1));
        captures.addAll(getCaptureLineIllegal(1, -1));
        captures.addAll(getCaptureLineIllegal(1, 1));
        return captures;
    }
    /*
    public ArrayList<Square> getDiagonalCapturesSimulation(Square[][] sim) {
        ArrayList<Square> captures = new ArrayList<Square>();
        captures.addAll(getCaptureLineSimulation(-1, -1, sim));
        captures.addAll(getCaptureLineSimulation(-1, 1, sim));
        captures.addAll(getCaptureLineSimulation(1, -1, sim));
        captures.addAll(getCaptureLineSimulation(1, 1, sim));
        return captures;
    }
    public ArrayList<Square> getHorizontalCapturesSimulation(Square[][] sim) {
        ArrayList<Square> captures = new ArrayList<Square>();
        captures.addAll(getCaptureLineSimulation(0, -1, sim));
        captures.addAll(getCaptureLineSimulation(0, 1, sim));
        return captures;
    }
    public ArrayList<Square> getVerticalCapturesSimulation(Square[][] sim) {
        ArrayList<Square> captures = new ArrayList<Square>();
        captures.addAll(getCaptureLineSimulation(-1, 0, sim));
        captures.addAll(getCaptureLineSimulation(1, 0, sim));
        return captures;
    }
    */
    protected boolean moveViable(Square[][] sim, Square moveTo) {
        sim[currentlyOn.row][currentlyOn.col].getPiece().moveTo(sim[moveTo.row][moveTo.col]);
        if (ChessBoard.isCheck(this.isWhite, sim)) {
            return false;
        }
        return true;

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
            if (moveViable(ChessBoard.getBoard.clone(), square)) {
                squares.add(square);
            }
            x += dx;
            y += dy;
        }
        return squares;
    }
    /*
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
    */
    private ArrayList<Square> getCaptureLineIllegal(int dx, int dy) {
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
    private ArrayList<Square> getCaptureLineLegal(int dx, int dy) {
        ArrayList<Square> captures = new ArrayList<Square>();
        int x = currentlyOn.row + dx;
        int y = currentlyOn.col + dy;
        while (x >= 0 && x < 8 && y >= 0 && y < 8) {
            Square square = ChessBoard.getSquare(x, y);
            if (square.getOccupied()) {
                if (square.getPiece().isWhite != isWhite && moveViable(ChessBoard.getBoard.clone(), square)) {
                    captures.add(square);
                }
                break;
            }
            x += dx;
            y += dy;
        }
        return captures;
    }
    /*
    private ArrayList<Square> getCaptureLineSimulation(int dx, int dy, Square[][] sim) {
        ArrayList<Square> captures = new ArrayList<Square>();
        int x = currentlyOn.row + dx;
        int y = currentlyOn.col + dy;
        while (x >= 0 && x < 8 && y >= 0 && y < 8) {
            Square square = sim[x][y];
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
    */
    /*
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
    */

    public String getType() {
        System.out.println(type);
        return type;
    }
}