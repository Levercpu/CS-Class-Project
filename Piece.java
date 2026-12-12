import java.util.ArrayList;
import java.util.HashMap;

abstract public class Piece {
    Square currentlyOn;
    boolean isWhite;
    boolean hasMoved;
    boolean justMadeFirstMove;
    public Square[] validMoves;
    public String type;

    public abstract HashMap<MovePair,ArrayList<MovePair>> getValidMoves();

    public abstract HashMap<MovePair,ArrayList<MovePair>> getValidCaptures();

    public abstract HashMap<MovePair,ArrayList<MovePair>> getValidNextTurnCaptures();
    // return new ArrayList<Square>(); // TODO: just use the movement methods but
    // only the exact squares that would
    // // break the loop~
    // }

    public abstract HashMap<MovePair,ArrayList<MovePair>> getAttacksPinned(Square[][] board);

    public Piece(Square startingSquare, boolean isWhite) {
        currentlyOn = startingSquare;
        this.isWhite = isWhite;
        startingSquare.setPiece(this);
        hasMoved = false;
        justMadeFirstMove = false;
    }
    public Piece(Square currentSquare, boolean isWhite, boolean hasMoved, boolean justMadeFirstMove) {
        currentlyOn = currentSquare;
        this.isWhite = isWhite;
        this.hasMoved = hasMoved;
        this.justMadeFirstMove = justMadeFirstMove;
    }
    public Piece copyPiece(Square sq) {
        return null;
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
        if (!justMadeFirstMove && !hasMoved) {
            justMadeFirstMove = true;
        } else if (justMadeFirstMove) {
            justMadeFirstMove = false;
        }
        currentlyOn.setPiece(null);
        currentlyOn = other;
        other.setPiece(this);
        hasMoved = true;

    }

    public HashMap<MovePair,ArrayList<MovePair>> getHorizontalLine() {
        HashMap<MovePair,ArrayList<MovePair>> squares = new HashMap<>();
        for (int i = currentlyOn.row - 1; i >= 0; i--) {
            if (ChessBoard.getSquareOccupied(i, currentlyOn.col))
                break;
            if (!moveViable(ChessBoard.getSquare(i, currentlyOn.col))) // technically should make not break and instead just skip this specific iteration
                break;
            ArrayList<MovePair> arrayList = new ArrayList<>();
            arrayList.add(new MovePair(currentlyOn,ChessBoard.getSquare(i, currentlyOn.col)));
            squares.put(new MovePair(currentlyOn,ChessBoard.getSquare(i, currentlyOn.col)),arrayList);
        }
        for (int i = currentlyOn.row + 1; i < 8; i++) {
            if (ChessBoard.getSquareOccupied(i, currentlyOn.col))
                break;
            if (!moveViable(ChessBoard.getSquare(i, currentlyOn.col)))
                break;
            ArrayList<MovePair> arrayList = new ArrayList<>();
            arrayList.add(new MovePair(currentlyOn, ChessBoard.getSquare(i, currentlyOn.col)));
            squares.put(new MovePair(currentlyOn, ChessBoard.getSquare(i, currentlyOn.col)),arrayList);
        }
        return squares;
    }

    public HashMap<MovePair,ArrayList<MovePair>> getHorizontalLineWithExtra() {
        HashMap<MovePair,ArrayList<MovePair>> squares = new HashMap<>();
        for (int i = currentlyOn.row - 1; i >= 0; i--) {
            ArrayList<MovePair> arrayList = new ArrayList<>();
            arrayList.add(new MovePair(currentlyOn, ChessBoard.getSquare(i, currentlyOn.col)));
            squares.put(new MovePair(currentlyOn,ChessBoard.getSquare(i, currentlyOn.col)),arrayList);
            if (ChessBoard.getSquareOccupied(i, currentlyOn.col))
                break;
        }
        for (int i = currentlyOn.row + 1; i < 8; i++) {
            ArrayList<MovePair> arrayList = new ArrayList<>();
            arrayList.add(new MovePair(currentlyOn, ChessBoard.getSquare(i, currentlyOn.col)));
            squares.put(new MovePair(currentlyOn, ChessBoard.getSquare(i, currentlyOn.col)),arrayList);
            if (ChessBoard.getSquareOccupied(i, currentlyOn.col))
                break;
        }
        return squares;
    }


    public HashMap<MovePair,ArrayList<MovePair>> getHorizontalCaptures() {
        HashMap<MovePair,ArrayList<MovePair>> captures = new HashMap<>();
        captures.putAll(getCaptureLine(-1, 0));
        captures.putAll(getCaptureLine(1, 0));
        return captures;
    }
    public HashMap<MovePair,ArrayList<MovePair>> getHorizontalCapturesPinned(Square[][] board) {
        HashMap<MovePair,ArrayList<MovePair>> captures = new HashMap<>();
        captures.putAll(getCaptureLinePinned(-1, 0, board));
        captures.putAll(getCaptureLinePinned(1, 0, board));
        return captures;
    }


    public HashMap<MovePair,ArrayList<MovePair>> getVerticalLine() {
        HashMap<MovePair,ArrayList<MovePair>> squares = new HashMap<>();
        for (int i = currentlyOn.col - 1; i >= 0; i--) {
            if (ChessBoard.getSquareOccupied(currentlyOn.row, i)) {
                // System.out.println(ChessBoard.getSquare(i, currentlyOn.x).getPiece());
                break;
            }
            if (!moveViable(ChessBoard.getSquare(currentlyOn.row, i)))
                break;
            ArrayList<MovePair> arrayList = new ArrayList<>();
            arrayList.add(new MovePair(currentlyOn, ChessBoard.getSquare(currentlyOn.row, i)));
            squares.put(new MovePair(currentlyOn, ChessBoard.getSquare(currentlyOn.row, i)),arrayList);
        }
        for (int i = currentlyOn.col + 1; i < 8; i++) {
            if (ChessBoard.getSquareOccupied(currentlyOn.row, i)) {
                // System.out.println(ChessBoard.getSquare(i, currentlyOn.x).getPiece());
                break;
            }
            if (!moveViable(ChessBoard.getSquare(currentlyOn.row, i)))
                break;
            ArrayList<MovePair> arrayList = new ArrayList<>();
            arrayList.add(new MovePair(currentlyOn,ChessBoard.getSquare(currentlyOn.row, i)));
            squares.put(new MovePair(currentlyOn,ChessBoard.getSquare(currentlyOn.row, i)), arrayList);
        }
        return squares;
    }

    public HashMap<MovePair,ArrayList<MovePair>> getVerticalLineWithExtra() {
        HashMap<MovePair,ArrayList<MovePair>> squares = new HashMap<>();
        for (int i = currentlyOn.col - 1; i >= 0; i--) {
            ArrayList<MovePair> arrayList = new ArrayList<>();
            arrayList.add(new MovePair(currentlyOn, ChessBoard.getSquare(currentlyOn.row, i)));
            squares.put(new MovePair(currentlyOn, ChessBoard.getSquare(currentlyOn.row, i)),arrayList);
            if (ChessBoard.getSquareOccupied(currentlyOn.row, i)) {
                // System.out.println(ChessBoard.getSquare(i, currentlyOn.x).getPiece());
                break;
            }
        }
        for (int i = currentlyOn.col + 1; i < 8; i++) {
            ArrayList<MovePair> arrayList = new ArrayList<>();
            arrayList.add(new MovePair(currentlyOn,ChessBoard.getSquare(currentlyOn.row, i)));
            squares.put(new MovePair(currentlyOn,ChessBoard.getSquare(currentlyOn.row, i)), arrayList);
            if (ChessBoard.getSquareOccupied(currentlyOn.row, i)) {
                // System.out.println(ChessBoard.getSquare(i, currentlyOn.x).getPiece());
                break;
            }
        }
        return squares;
    }

    public HashMap<MovePair,ArrayList<MovePair>> getVerticalCaptures() {
        HashMap<MovePair,ArrayList<MovePair>> captures = new HashMap<>();
        captures.putAll(getCaptureLine(0, -1));
        captures.putAll(getCaptureLine(0, 1));
        return captures;
    }
    public HashMap<MovePair,ArrayList<MovePair>> getVerticalCapturesPinned(Square[][] board) {
        HashMap<MovePair,ArrayList<MovePair>> captures = new HashMap<>();
        captures.putAll(getCaptureLinePinned(0, -1, board));
        captures.putAll(getCaptureLinePinned(0, 1, board));
        return captures;
    }

    public HashMap<MovePair,ArrayList<MovePair>> getDiagonalLines() {
        HashMap<MovePair, ArrayList<MovePair>> moves = new HashMap<>();
        moves.putAll(getLine(-1, -1));
        moves.putAll(getLine(-1, 1));
        moves.putAll(getLine(1, -1));
        moves.putAll(getLine(1, 1));
        return moves;
    }

    public HashMap<MovePair,ArrayList<MovePair>> getDiagonalLinesWithExtra() {
        HashMap<MovePair,ArrayList<MovePair>> moves = new HashMap<>();
        moves.putAll(getLineWithExtra(-1, -1));
        moves.putAll(getLineWithExtra(-1, 1));
        moves.putAll(getLineWithExtra(1, -1));
        moves.putAll(getLineWithExtra(1, 1));
        return moves;
    }

    public HashMap<MovePair,ArrayList<MovePair>> getDiagonalCaptures() {
        HashMap<MovePair, ArrayList<MovePair>> captures = new HashMap<>();
        captures.putAll(getCaptureLine(-1, -1));
        captures.putAll(getCaptureLine(-1, 1));
        captures.putAll(getCaptureLine(1, -1));
        captures.putAll(getCaptureLine(1, 1));
        return captures;
    }
    public HashMap<MovePair,ArrayList<MovePair>> getDiagonalCapturesPinned(Square[][] board) {
        HashMap<MovePair, ArrayList<MovePair>> captures = new HashMap<>();
        captures.putAll(getCaptureLinePinned(-1, -1, board));
        captures.putAll(getCaptureLinePinned(-1, 1, board));
        captures.putAll(getCaptureLinePinned(1, -1, board));
        captures.putAll(getCaptureLinePinned(1, 1, board));
        return captures;
    }


    private HashMap<MovePair, ArrayList<MovePair>> getLine(int dx, int dy) {
        HashMap<MovePair, ArrayList<MovePair>> moves = new HashMap<>();
        int x = currentlyOn.row + dx;
        int y = currentlyOn.col + dy;
        while (x >= 0 && x < 8 && y >= 0 && y < 8) {
            Square square = ChessBoard.getSquare(x, y);
            if (square.getOccupied()) {
                break;
            }
            if (!moveViable(square))
                break;
            ArrayList<MovePair> arrayList = new ArrayList<>();
            arrayList.add(new MovePair(currentlyOn, square));
            moves.put(new MovePair(currentlyOn, square), arrayList);
            x += dx;
            y += dy;
        }
        return moves;
    }

    private HashMap<MovePair,ArrayList<MovePair>> getLineWithExtra(int dx, int dy) {
        HashMap<MovePair,ArrayList<MovePair>> moves = new HashMap<>();
        int x = currentlyOn.row + dx;
        int y = currentlyOn.col + dy;
        while (x >= 0 && x < 8 && y >= 0 && y < 8) {
            Square square = ChessBoard.getSquare(x, y);
            ArrayList<MovePair> arrayList = new ArrayList<>();
            arrayList.add(new MovePair(currentlyOn, square));
            moves.put(new MovePair(currentlyOn, square), arrayList);
            if (square.getOccupied()) {
                break;
            }
            x += dx;
            y += dy;
        }
        return moves;
    }

    private HashMap<MovePair, ArrayList<MovePair>> getCaptureLine(int dx, int dy) {
        HashMap<MovePair, ArrayList<MovePair>> captures = new HashMap<>();
        int x = currentlyOn.row + dx;
        int y = currentlyOn.col + dy;
        while (x >= 0 && x < 8 && y >= 0 && y < 8) {
            Square square = ChessBoard.getSquare(x, y);
            if (!moveViable(square))
                break;
            if (square.getOccupied()) {
                if (square.getPiece().isWhite != isWhite) {
                    ArrayList<MovePair> arrayList = new ArrayList<>();
                    arrayList.add(new MovePair(currentlyOn, square));
                    captures.put(new MovePair(currentlyOn, square), arrayList);
                }
                break;
            }
            x += dx;
            y += dy;
        }
        return captures;
    }
    private HashMap<MovePair, ArrayList<MovePair>> getCaptureLinePinned(int dx, int dy, Square[][] board) {
        HashMap<MovePair, ArrayList<MovePair>> captures = new HashMap<>();
        int x = currentlyOn.row + dx;
        int y = currentlyOn.col + dy;
        while (x >= 0 && x < 8 && y >= 0 && y < 8) {
            Square square = board[x][y];
            if (square.getOccupied()) {
                if (square.getPiece().isWhite != isWhite) {
                    ArrayList<MovePair> arrayList = new ArrayList<>();
                    arrayList.add(new MovePair(board[currentlyOn.row][currentlyOn.col], square));
                    captures.put(new MovePair(board[currentlyOn.row][currentlyOn.col], square), arrayList);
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
            squares.add(ChessBoard.getSquare(x, y));
            x += dRow;
            y += dCol;
        }
        return squares;
    }
    public boolean moveViable(Square s) {
        Square[][] board = new Square[8][8];
        for (Square[] row : ChessBoard.getBoard) {
            for (Square sq : row) {
                board[sq.row][sq.col] = ChessBoard.getBoard[sq.row][sq.col].copySquare();
            }
        }
        board[currentlyOn.row][currentlyOn.col].getPiece().moveTo(board[s.row][s.col]);
        if (ChessBoard.isCheck(isWhite, board)) {
            return false;
        }
        return true;
    }
    public boolean moveViableHash(ArrayList<MovePair> moves) {
        Square[][] board = new Square[8][8];
        for (Square[] row : ChessBoard.getBoard) {
            for (Square sq : row) {
                board[sq.row][sq.col] = ChessBoard.getBoard[sq.row][sq.col].copySquare();
            }
        }
        for (MovePair m : moves) {
            board[m.from.row][m.from.col].getPiece().moveTo(board[m.to.row][m.to.col]);
        }
        if (ChessBoard.isCheck(isWhite, board)) {
            return false;
        }
        return true;
    }
    public String getType() {
        return type;
    }
}