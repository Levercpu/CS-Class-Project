import java.util.ArrayList;
import java.util.HashMap;

/**
 * Defines the movement operations required by chess pieces.
 */
interface PieceMovement {
    HashMap<MovePair, ArrayList<MovePair>> getValidMoves();
    HashMap<MovePair, ArrayList<MovePair>> getValidCaptures();
    HashMap<MovePair, ArrayList<MovePair>> getValidNextTurnCaptures();
    HashMap<MovePair, ArrayList<MovePair>> getAttacksPinned(Square[][] board);
}

/**
 * Provides common state and movement behavior for chess pieces.
 */
abstract public class Piece implements PieceMovement {
    Square currentlyOn;
    boolean isWhite;
    boolean hasMoved;
    boolean justMadeFirstMove;
    public Square[] validMoves;
    public String type;

    // return new ArrayList<Square>(); // TODO: just use the movement methods but
    // only the exact squares that would
    // // break the loop~
    // }

    /** Creates a new piece with specified properties, leaving {@code hasMoved} and {@code justMadeFirstMove} to default values of false
     * @param startingSquare The square to place the piece on
     * @param isWhite Whether the piece is a white piece or not
     */
    public Piece(Square startingSquare, boolean isWhite) {
        currentlyOn = startingSquare;
        this.isWhite = isWhite;
        hasMoved = false;
        justMadeFirstMove = false;
        if (startingSquare != null) {
            startingSquare.setPiece(this);
        }
    }

    /** Creates a new piece with specified properties
     * @param currentSquare The square to place the piece on
     * @param isWhite Whether the piece is a white piece or not
     * @param hasMoved True if the piece has moved at least once and false otherwise
     * @param justMadeFirstMove True if and only if the piece has just made its first move last turn
     */
    public Piece(Square currentSquare, boolean isWhite, boolean hasMoved, boolean justMadeFirstMove) {
        currentlyOn = currentSquare;
        this.isWhite = isWhite;
        this.hasMoved = hasMoved;
        this.justMadeFirstMove = justMadeFirstMove;
        if (currentSquare != null) {
            currentSquare.setPiece(this);
        }
    }

    /** Overridden method that, in concrete classes, constructs a piece based on the current piece
     * @param sq The square that gives an associated positioning of the cloned piece (the piece is placed on a clone of sq that has identical instance variables)
     * @return The piece created
     */
    public Piece copyPiece(Square sq) {
        return null;
    }

    /** Moves the current piece to the Square {@code other}
     * @param other The square to move this piece to
     */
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
        boolean isTwoSquarePawnPush = (this instanceof Pawn)
                && Math.abs(other.row - currentlyOn.row) == 2;
        justMadeFirstMove = isTwoSquarePawnPush;
        currentlyOn.setPiece(null);
        currentlyOn = other;
        other.setPiece(this);
        hasMoved = true;

    }

    /** Gets a horizontal line with respect to this piece along the board that the piece may move along
     * @return A {@code HashMap<MovePair, ArrayList<MovePair>>} that at each key of a MovePair, contains a singular MovePair in an ArrayList that depicts that move, where altogether the map indicates each square along the horizontal axis of the current piece that the piece may move to
     */
    public HashMap<MovePair,ArrayList<MovePair>> getHorizontalLine() {
        HashMap<MovePair,ArrayList<MovePair>> squares = new HashMap<>();
        for (int i = currentlyOn.row - 1; i >= 0; i--) {
            if (ChessBoard.getSquareOccupied(i, currentlyOn.col))
                break;
            if (!moveViable(ChessBoard.getSquare(i, currentlyOn.col))) // technically should make not break and instead just skip this specific iteration
                continue;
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

    /** Gets a horizontal line with respect to this piece along the board that the piece may move along and in addition, the spots where capture is possible
     * @return A {@code HashMap<MovePair, ArrayList<MovePair>>} that at each key of a MovePair, contains a singular MovePair in an ArrayList that depicts that move, where altogether the map indicates each square along the horizontal axis of the current piece that the piece may move to or capture on
     */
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

    /** Gets all squares along the horizontal axis with respect to this piece that the piece can legally take
     * @return A {@code HashMap<MovePair, ArrayList<MovePair>>} that at each key of a MovePair, contains a singular MovePair in an ArrayList that depicts that move, where altogether the map indicates each square along the horizontal axis of the current piece that the piece may take on
     */
    public HashMap<MovePair,ArrayList<MovePair>> getHorizontalCaptures() {
        HashMap<MovePair,ArrayList<MovePair>> captures = new HashMap<>();
        captures.putAll(getCaptureLine(-1, 0));
        captures.putAll(getCaptureLine(1, 0));
        return captures;
    }

    /** Gets all squares along the horizontal axis with respect to this piece that the piece currently threatens, even if it cannot legally take (useful for seeing if a piece is checking the king)
     * @param board The simulated board to create the lines over
     * @return A {@code HashMap<MovePair, ArrayList<MovePair>>} that at each key of a MovePair, contains a singular MovePair in an ArrayList that depicts that move, where altogether the map indicates each square along the horizontal axis of the current piece on {@code board} that the current piece threatens
     */
    public HashMap<MovePair,ArrayList<MovePair>> getHorizontalCapturesPinned(Square[][] board) {
        HashMap<MovePair,ArrayList<MovePair>> captures = new HashMap<>();
        captures.putAll(getCaptureLinePinned(-1, 0, board));
        captures.putAll(getCaptureLinePinned(1, 0, board));
        return captures;
    }

    /** Gets a vertical line with respect to this piece along the board that the piece may move along
     * @return A {@code HashMap<MovePair, ArrayList<MovePair>>} that at each key of a MovePair, contains a singular MovePair in an ArrayList that depicts that move, where altogether the map indicates each square along the vertical axis of the current piece that the piece may move to
     */
    public HashMap<MovePair,ArrayList<MovePair>> getVerticalLine() {
        HashMap<MovePair,ArrayList<MovePair>> squares = new HashMap<>();
        for (int i = currentlyOn.col - 1; i >= 0; i--) {
            if (ChessBoard.getSquareOccupied(currentlyOn.row, i)) {
                // System.out.println(ChessBoard.getSquare(i, currentlyOn.x).getPiece());
                break;
            }
            if (!moveViable(ChessBoard.getSquare(currentlyOn.row, i)))
                continue;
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
    /** Gets a vertical line with respect to this piece along the board that the piece may move along and in addition, the spots where capture is possible
     * @return A {@code HashMap<MovePair, ArrayList<MovePair>>} that at each key of a MovePair, contains a singular MovePair in an ArrayList that depicts that move, where altogether the map indicates each square along the vertical axis of the current piece that the piece may move to or capture on
     */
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

    /** Gets all squares along the vertical axis with respect to this piece that the piece can legally take
     * @return A {@code HashMap<MovePair, ArrayList<MovePair>>} that at each key of a MovePair, contains a singular MovePair in an ArrayList that depicts that move, where altogether the map indicates each square along the vertical axis of the current piece that the piece may take on
     */
    public HashMap<MovePair,ArrayList<MovePair>> getVerticalCaptures() {
        HashMap<MovePair,ArrayList<MovePair>> captures = new HashMap<>();
        captures.putAll(getCaptureLine(0, -1));
        captures.putAll(getCaptureLine(0, 1));
        return captures;
    }
    /** Gets all squares along the vertical axis with respect to this piece that the piece currently threatens, even if it cannot legally take (useful for seeing if a piece is checking the king)
     * @param board The simulated board to create the lines over
     * @return A {@code HashMap<MovePair, ArrayList<MovePair>>} that at each key of a MovePair, contains a singular MovePair in an ArrayList that depicts that move, where altogether the map indicates each square along the vertical axis of the current piece on {@code board} that the current piece threatens
     */
    public HashMap<MovePair,ArrayList<MovePair>> getVerticalCapturesPinned(Square[][] board) {
        HashMap<MovePair,ArrayList<MovePair>> captures = new HashMap<>();
        captures.putAll(getCaptureLinePinned(0, -1, board));
        captures.putAll(getCaptureLinePinned(0, 1, board));
        return captures;
    }

    /** Gets all squares along the diagonals with respect to this piece that the piece can legally move to
     * @return A {@code HashMap<MovePair, ArrayList<MovePair>>} that at each key of a MovePair, contains a singular MovePair in an ArrayList that depicts that move, where altogether the map indicates each square along the diagonals of the current piece that the piece may move to
     */
    public HashMap<MovePair,ArrayList<MovePair>> getDiagonalLines() {
        HashMap<MovePair, ArrayList<MovePair>> moves = new HashMap<>();
        moves.putAll(getLine(-1, -1));
        moves.putAll(getLine(-1, 1));
        moves.putAll(getLine(1, -1));
        moves.putAll(getLine(1, 1));
        return moves;
    }
    /** Gets diagonal lines with respect to this piece along the board that the piece may move along and in addition, the spots where capture is possible
     * @return A {@code HashMap<MovePair, ArrayList<MovePair>>} that at each key of a MovePair, contains a singular MovePair in an ArrayList that depicts that move, where altogether the map indicates each square along the diagonal axes of the current piece that the piece may move to or capture on
     */
    public HashMap<MovePair,ArrayList<MovePair>> getDiagonalLinesWithExtra() {
        HashMap<MovePair,ArrayList<MovePair>> moves = new HashMap<>();
        moves.putAll(getLineWithExtra(-1, -1));
        moves.putAll(getLineWithExtra(-1, 1));
        moves.putAll(getLineWithExtra(1, -1));
        moves.putAll(getLineWithExtra(1, 1));
        return moves;
    }

    /** Gets all squares along the diagonals with respect to this piece that the piece can legally take
     * @return A {@code HashMap<MovePair, ArrayList<MovePair>>} that at each key of a MovePair, contains a singular MovePair in an ArrayList that depicts that move, where altogether the map indicates each square along the diagonals of the current piece that the piece may take on
     */
    public HashMap<MovePair,ArrayList<MovePair>> getDiagonalCaptures() {
        HashMap<MovePair, ArrayList<MovePair>> captures = new HashMap<>();
        captures.putAll(getCaptureLine(-1, -1));
        captures.putAll(getCaptureLine(-1, 1));
        captures.putAll(getCaptureLine(1, -1));
        captures.putAll(getCaptureLine(1, 1));
        return captures;
    }

    /** Gets all squares along the diagonals with respect to this piece that the piece currently threatens, even if it cannot legally take (useful for seeing if a piece is checking the king)
     * @param board The simulated board to create the lines over
     * @return A {@code HashMap<MovePair, ArrayList<MovePair>>} that at each key of a MovePair, contains a singular MovePair in an ArrayList that depicts that move, where altogether the map indicates each square along the diagonals of the current piece on {@code board} that the current piece threatens
     */
    public HashMap<MovePair,ArrayList<MovePair>> getDiagonalCapturesPinned(Square[][] board) {
        HashMap<MovePair, ArrayList<MovePair>> captures = new HashMap<>();
        captures.putAll(getCaptureLinePinned(-1, -1, board));
        captures.putAll(getCaptureLinePinned(-1, 1, board));
        captures.putAll(getCaptureLinePinned(1, -1, board));
        captures.putAll(getCaptureLinePinned(1, 1, board));
        return captures;
    }

    /** Gets a line along which a piece can legally move
     * @param dx The increment of x to move along the board after a single MovePair has checked for addition to HashMap that represents the line which a piece can move along
     * @param dy The increment of y to move along the board after a single MovePair has checked for addition to HashMap that represents the line which a piece can move along
     * @return A {@code HashMap<MovePair, ArrayList<MovePair>>} that at each key of a MovePair, contains a singular MovePair in an ArrayList that depicts that move, where altogether the map indicates each square a piece may legally move to
     */
    private HashMap<MovePair, ArrayList<MovePair>> getLine(int dx, int dy) {
        HashMap<MovePair, ArrayList<MovePair>> moves = new HashMap<>();
        int x = currentlyOn.row + dx;
        int y = currentlyOn.col + dy;
        while (x >= 0 && x < 8 && y >= 0 && y < 8) {
            Square square = ChessBoard.getSquare(x, y);
            if (square.getOccupied()) {
                break;
            }
            if (moveViable(square)) {
                ArrayList<MovePair> arrayList = new ArrayList<>();
                arrayList.add(new MovePair(currentlyOn, square));
                moves.put(new MovePair(currentlyOn, square), arrayList);
            }
            x += dx;
            y += dy;
        }
        return moves;
    }

    /** Gets a line with respect to this piece along the board that the piece may move along and in addition, the spots where capture is possible
     * @param dx The amount to increment the column when checking the next square to analyze along the line
     * @param dy The amount to increment the row when checking the next square to analyze along the line
     * @return A {@code HashMap<MovePair, ArrayList<MovePair>>} that at each key of a MovePair, contains a singular MovePair in an ArrayList that depicts that move, where altogether the map indicates each square a piece may legally move to or capture
     */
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

    /** Gets a line depicting squares a piece can legally capture to
     * @param dx The increment of x to move along the board after a single MovePair has checked for addition to HashMap that represents the line which a piece can take on
     * @param dy The increment of y to move along the board after a single MovePair has checked for addition to HashMap that represents the line which a piece can take on
     * @return A {@code HashMap<MovePair, ArrayList<MovePair>>} that at each key of a MovePair, contains a singular MovePair in an ArrayList that depicts that move, where altogether the map indicates each square a piece may legally take on along the line
     */
    private HashMap<MovePair, ArrayList<MovePair>> getCaptureLine(int dx, int dy) {
        HashMap<MovePair, ArrayList<MovePair>> captures = new HashMap<>();
        int x = currentlyOn.row + dx;
        int y = currentlyOn.col + dy;
        while (x >= 0 && x < 8 && y >= 0 && y < 8) {
            Square square = ChessBoard.getSquare(x, y);
            if (square.getOccupied()) {
                if (square.getPiece().isWhite != isWhite && moveViable(square)) {
                    ArrayList<MovePair> arrayList = new ArrayList<>();
                    MovePair move = new MovePair(currentlyOn, square);
                    arrayList.add(move);
                    captures.put(move, arrayList);
                }
                break;
            }
            x += dx;
            y += dy;
        }
        return captures;
    }

    /** Gets a line showing the squares a pinned piece can attack, even if the move is illegal (useful since pinned pieces can threaten the king even if they cannot legally move there)
     * @param dx The increment of x to move along the board after a single MovePair has been added to HashMap that represents the line which a piece threatens
     * @param dy The increment of y to move along the board after a single MovePair has been added to HashMap that represents the line which a piece threatens
     * @param board The simulated board to create the line over
     * @return A {@code HashMap<MovePair, ArrayList<MovePair>>} that at each key of a MovePair, contains a singular MovePair in an ArrayList that depicts that move, where altogether the map indicates each square a piece threatens on {@code board} along the line
     */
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

    /** Kill this method? Looks like nobody is using it.
     * @param dRow
     * @param dCol
     * @return
     */
    public ArrayList<Square> getUninterruptedLine(int dRow, int dCol) {
        ArrayList<Square> squares = new ArrayList<>();
        int x = currentlyOn.row + dRow;
        int y = currentlyOn.col + dCol;
        while (x >= 0 && x < 8 && y >= 0 && y < 8) {
            squares.add(ChessBoard.getSquare(x, y));
            x += dRow;
            y += dCol;
        }
        return squares;
    }


    /** Checks if a move would place one's own king in check by playing a move on a simulated copy of the board and using the isCheck() function
     * @param s The square the piece is aiming to move to
     * @return True if the move is legal and false if it places one's king in check
     */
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

    /** Similar in functionality to moveViable(), except this one takes in a list of MovePair objects; it performs all moves in the list and then checks if one's own king is in check
     * @param moves The list of moves to perform
     * @return True if the set of moves are legal and false if the moves leave one's own king in check
     */
    public boolean moveViableHash(ArrayList<MovePair> moves) {
        Square[][] board = new Square[8][8];
        for (Square[] row : ChessBoard.getBoard) {
            for (Square sq : row) {
                board[sq.row][sq.col] = ChessBoard.getBoard[sq.row][sq.col].copySquare();
            }
        }
        for (MovePair m : moves) {
            Piece moving = board[m.from.row][m.from.col].getPiece();
            if (moving == null) {
                return false;
            }
            if (moving instanceof Pawn && m.from.col != m.to.col
                    && !board[m.to.row][m.to.col].getOccupied()) {
                Square epSquare = board[m.from.row][m.to.col];
                if (epSquare.getOccupied()) {
                    epSquare.getPiece().currentlyOn = null;
                    epSquare.setPiece(null);
                }
            }
            moving.moveTo(board[m.to.row][m.to.col]);
        }
        if (ChessBoard.isCheck(isWhite, board)) {
            return false;
        }
        return true;
    }

    /** Returns a String symbolizing the type of piece the object is
     * @return The instance variable {@code type} which consists of a String that represents the piece ("Q", "B", "K", "N", "R", "P" for Queen, Bishop, King, Knight, Rook, and Pawn respectively)
     */
    public String getType() {
        return type;
    }
}