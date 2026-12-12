import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;

/**
 * Stores a board position and side to move for repetition-rule checks.
 */
class PositionSnapshot {
    public Square[][] chessBoard;
    public boolean whiteToMove;

    /**
     * Stores a snapshot of the position for the purpose of checking if a position has been repeated three times with three move rule.
     * @param chessBoard the current 8x8 array of Squares and their values.
     * @param whiteToMove if it is white's turn to move
     */
    public PositionSnapshot(Square[][] chessBoard, boolean whiteToMove) {
        this.chessBoard = chessBoard;
        this.whiteToMove = whiteToMove;
    }

    /**
     * Being able to check if the 2 snapshots are actually equal
     * @param o   the reference object with which to compare.
     * @return
     */
    @Override
    public boolean equals(Object o) {
        PositionSnapshot other = (PositionSnapshot) o;
        if (other.whiteToMove != whiteToMove) {
            return false;
        }
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                if (!chessBoard[row][col].getOccupied() || other.chessBoard[row][col].getOccupied()
                        || !Objects.equals(chessBoard[row][col].getPiece().type, other.chessBoard[row][col].getPiece().type)
                        || !chessBoard[row][col].getPiece().isWhite == other.chessBoard[row][col].getPiece().isWhite) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public int hashCode() {
        return Objects.hash(Arrays.deepHashCode(chessBoard), whiteToMove);
    }
}

/**
 * Stores and manages the chessboard, piece positions, move history, and game rules.
 */
public class ChessBoard implements Iterable<Square> {

    private static Square[][] chessBoard = new Square[8][8];
    public static Square[][] getBoard = chessBoard;
    private Square[][] empty = new Square[8][8];
    private int level;
    private static boolean whiteTurnToMove = true;
    private static HashMap<MovePair, ArrayList<MovePair>> possibleMoves = new HashMap<>();
    private static int counter = 0;
    public static ArrayList<PositionSnapshot> positionHistory = new ArrayList<>();
    private static final MoveStack<BoardState> undoStack = new MoveStack<>();
    private static final MoveStack<BoardState> redoStack = new MoveStack<>();
    private static final MoveStack<MoveHistoryNode> redoHistoryStack = new MoveStack<>();
    private static MoveHistoryNode historyRoot = new MoveHistoryNode("Game start", null);
    private static MoveHistoryNode currentHistoryNode = historyRoot;
    private static boolean gameEnded = false;

    /**
     * Reports whether the current game has ended.
     *
     * @return {@code true} if the game is over
     */
    public static boolean isGameEnded() {
        return gameEnded;
    }

    /**
     * Used for going back and forth in moves.
     */
    private static final class MoveHistoryNode {
        private final String label;
        private final MoveHistoryNode parent;
        private final ArrayList<MoveHistoryNode> children = new ArrayList<>();

        private MoveHistoryNode(String label, MoveHistoryNode parent) {
            this.label = label;
            this.parent = parent;
        }
    }

    /**
     * The current state of the board which has extra stuff on top of a piece array like if pieces have moved,
     * or have just made first move, or what move you are on
     */
    private static final class BoardState {
        private final Piece[][] pieces = new Piece[8][8];
        private final boolean[][] hasMoved = new boolean[8][8];
        private final boolean[][] justMadeFirstMove = new boolean[8][8];
        private final boolean whiteTurn;
        private final int moveCounter;
        private final ArrayList<PositionSnapshot> history;

        private BoardState() {
            for (int row = 0; row < 8; row++) {
                for (int col = 0; col < 8; col++) {
                    Piece piece = chessBoard[row][col].getPiece();
                    pieces[row][col] = piece;
                    if (piece != null) {
                        hasMoved[row][col] = piece.hasMoved;
                        justMadeFirstMove[row][col] = piece.justMadeFirstMove;
                    }
                }
            }
            whiteTurn = whiteTurnToMove;
            moveCounter = counter;
            history = new ArrayList<>(positionHistory);
        }

        /**
         * Restores the current state of the board to the BoardState values within the class
         */
        private void restore() {
            for (Square[] row : chessBoard) {
                for (Square square : row) {
                    Piece piece = square.getPiece();
                    if (piece != null) {
                        piece.currentlyOn = null;
                    }
                    square.setPiece(null);
                }
            }
            for (int row = 0; row < 8; row++) {
                for (int col = 0; col < 8; col++) {
                    Piece piece = pieces[row][col];
                    if (piece != null) {
                        piece.hasMoved = hasMoved[row][col];
                        piece.justMadeFirstMove = justMadeFirstMove[row][col];
                        piece.currentlyOn = chessBoard[row][col];
                        chessBoard[row][col].setPiece(piece);
                    }
                }
            }
            whiteTurnToMove = whiteTurn;
            counter = moveCounter;
            positionHistory.clear();
            positionHistory.addAll(history);
            possibleMoves.clear();
        }
    }

    /**
     * The stack of moves and the states of the board at each move step. Being FILO, so able to go back starting at the latest move.
     * @param <T> What the movestack is of.
     */
    private static final class MoveStack<T> {
        private Node<T> top;

        private void push(T value) {
            top = new Node<>(value, top);
        }

        private T pop() {
            if (top == null) {
                throw new NoSuchElementException("Cannot pop an empty move stack");
            }
            T value = top.value;
            top = top.next;
            return value;
        }

        private boolean isEmpty() {
            return top == null;
        }

        private void clear() {
            top = null;
        }

        private static final class Node<T> {
            private final T value;
            private final Node<T> next;

            private Node(T value, Node<T> next) {
                this.value = value;
                this.next = next;
            }
        }
    }

    public static javax.swing.tree.DefaultMutableTreeNode getMoveHistoryTree() {
        return createTreeNode(historyRoot);
    }

    /**
     * Generates a tree node by using a MoveHistoryNode and appending its children to it.
     * @param node The node for which the tree is started at
     * @return returns a javax tree node.
     */
    private static javax.swing.tree.DefaultMutableTreeNode createTreeNode(MoveHistoryNode node) {
        javax.swing.tree.DefaultMutableTreeNode treeNode =
                new javax.swing.tree.DefaultMutableTreeNode(
                        node == currentHistoryNode ? node.label + " (current)" : node.label);
        for (MoveHistoryNode child : node.children) {
            treeNode.add(createTreeNode(child));
        }
        return treeNode;
    }

    private static ArrayList<Piece> whitePieces = new ArrayList<Piece>();
    private static ArrayList<Piece> blackPieces = new ArrayList<Piece>();
    public static void addToWhitePieces(Piece p) {
        whitePieces.add(p);
    }
    public static void addToBlockPieces(Piece p) {
        blackPieces.add(p);
    }
    public static void removeFromWhitePieces(Piece p) {
        whitePieces.remove(p);
    }
    public static void removeFromBlackPieces(Piece p) {
        blackPieces.remove(p);
    }
    static {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                chessBoard[row][col] = new Square(row, col);
            }
        }
    }

    @Override
    public Iterator<Square> iterator() {
        return new BoardIterator(chessBoard);
    }

    /**
     * Iterates through a board so you dont have to do 2 for loops (not that much of a hassle but cleaner). 
     */
    private static final class BoardIterator implements Iterator<Square> {
        private final Square[][] squares;
        private int index;

        private BoardIterator(Square[][] squares) {
            this.squares = squares;
        }

        @Override
        public boolean hasNext() {
            return index < squares.length * squares[0].length;
        }

        @Override
        public Square next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            int columns = squares[0].length;
            Square square = squares[index / columns][index % columns];
            index++;
            return square;
        }
    }

    /**
     * Updates all the moves pieces currently have (hashmap MovePair -> ArrayList)
     * This is so you are able to get the up to date arraylist using a movepair
     */
    public static void updateMoveSet() {
        possibleMoves.clear();
        for (Square[] row : chessBoard) {
            for (Square square : row) {
                if (square.getOccupied()) {
                    possibleMoves.putAll(square.getPiece().getValidMoves());
                    possibleMoves.putAll(square.getPiece().getValidCaptures());
                }
            }
        }
    }

    /**
     * Uses the Hashmap to get all the moves connected to the movepair
     * @param movePair the representative move (how it looks like on a board)
     * @return
     */
    public static ArrayList<MovePair> getMoves(MovePair movePair) {
        for (MovePair pair : possibleMoves.keySet()) {
            if (pair.equals(movePair)) {
                return possibleMoves.get(pair);
            }
        }
        return new ArrayList<>();
    }

    /**
     * Check if all the parameters a method is trying to input for a square are valid (within bounds, of the right occupation, etc.)
     * @param row
     * @param col
     * @param wantOccupied
     * @param okayIfAttacked
     * @param isWhite
     * @param board the current board (for potential of simulation)
     * @return if the square is valid
     */
    public static boolean isValidSquareCoords(int row, int col, boolean wantOccupied, boolean okayIfAttacked,
            boolean isWhite, Square[][] board) {
        return row <= 7 && row >= 0 && col <= 7 && col >= 0 && board[row][col].getOccupied() == wantOccupied
                && (!wantOccupied || isWhite != board[row][col].getPiece().isWhite);
    }

    /**
     * Adds a MovePair -> Arraylist mapping into the Hashmap based on if the Movepair satisfies conditions like being within bounds
     * being occupied, not being attacked, being of the right color,
     * @param list the hashmap into which you will add a move into
     * @param currentlyOn
     * @param row
     * @param col
     * @param wantOccupied
     * @param okayIfAttacked
     * @param isWhite
     * @param okayInCheck
     * @param board to allow for simulated board.
     */
    public static void addUnified(HashMap<MovePair, ArrayList<MovePair>> list, Square currentlyOn, int row, int col,
            boolean wantOccupied,
            boolean okayIfAttacked, boolean isWhite, boolean okayInCheck, Square[][] board) {
        if (isValidSquareCoords(row, col, wantOccupied, okayIfAttacked, isWhite, board)
                && (okayInCheck || currentlyOn.getPiece().moveViable(board[row][col]))) {
            ArrayList<MovePair> arrayList = new ArrayList<>();
            arrayList.add(new MovePair(currentlyOn, board[row][col]));
            list.put(new MovePair(currentlyOn, board[row][col]), arrayList);
        }
    }

    /**
     * Just refers to the other addUnified but uses a parameter of chessBoard (if you dont need simulation)
     * @param list
     * @param currentlyOn
     * @param row
     * @param col
     * @param wantOccupied
     * @param okayIfAttacked
     * @param isWhite
     * @param okayInCheck
     */
    public static void addUnified(HashMap<MovePair, ArrayList<MovePair>> list, Square currentlyOn, int row, int col,
            boolean wantOccupied,
                                  boolean okayIfAttacked, boolean isWhite, boolean okayInCheck) {
        addUnified(list,currentlyOn,row,col,wantOccupied,okayIfAttacked,isWhite,okayInCheck,chessBoard);
    }
    public static boolean getSquareOccupied(int row, int col) {
        return chessBoard[row][col].getOccupied();
    }

    public static boolean getSquareOccupied(Square square) {
        return chessBoard[square.row][square.col].getOccupied();
    }

    public static Square getSquare(int row, int col) {
        return chessBoard[row][col];
    }

    public static boolean isAttacked(Square square, boolean whitePlayer) {
        return isAttacked(square, whitePlayer
                                , chessBoard);
    }

    /**
     * Checks if a square is attacked by any piece within the board.
     * @param square The square you are checking
     * @param whitePlayer the square being attacked from view of white player.
     * @param board The board you are seeing if the pieces attack the square from, allows for simulation
     * @return
     */
    public static boolean isAttacked(Square square, boolean whitePlayer, Square[][] board) {
        for (Square[] row : board) {
            for (Square sq : row) {
                if (!sq.equals(square)) {
                    if (sq.getOccupied()) {
                        Piece p = sq.getPiece();
                        if (p.isWhite != whitePlayer
                                && p.getAttacksPinned(board).containsKey(new MovePair(sq, square))) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    public static boolean isAttacked(int row, int col, boolean whitePlayer) {
        return isAttacked(getSquare(row, col), whitePlayer);
    }

    /**
     * Finds the king square of the correct color on the boaed.
     * @param whitePlayer
     * @param board
     * @return
     */
    public static Square getKingSquare(boolean whitePlayer, Square[][] board) {
        Square kingSquare = null; // yeah so the chess board doesn't know where the king is so it has to search
        // for it every time

        for (Square[] row : board) {
            for (Square sq : row) {
                if (sq.getOccupied()) {
                    if (sq.getPiece() instanceof King
                            && (whitePlayer ? sq.getPiece().isWhite : !sq.getPiece().isWhite)) {
                        kingSquare = sq;
                        return kingSquare;
                    }
                }
            }
        }
        return null;
    }

    public static boolean isCheck(boolean whitePlayer) {
        return isCheck(whitePlayer, chessBoard);
    }

    /**
     * Checks if the king of a certain color on a board is in check.
     * @param whitePlayer
     * @param board the board input allows for simulation
     * @return
     */
    public static boolean isCheck(boolean whitePlayer, Square[][] board) {
        Square kingSquare = getKingSquare(whitePlayer, board);
        if (kingSquare == null) {
            return false;
        }
        return isAttacked(kingSquare, whitePlayer, board);
    }

    /**
     * Performs a computer move (routes to stockfish or random or obvious move)
     * @param isWhite
     * @param level
     * @return if it is succesful
     */
    public boolean computerMove(boolean isWhite, int level) {
        System.out.println(level + "ewewe");

        boolean moved = switch (level) {
            case 0 -> makeRandomMove(isWhite);
            case 1 -> makeObviousMove(isWhite);
            case 2 -> stockfishMove(isWhite, 4);
            case 3 -> stockfishMove(isWhite, 7);
            case 4 -> stockfishMove(isWhite, 15);
            default -> makeRandomMove(isWhite);
        };
        if (ChessGame.fogOfWar) {

            System.err.println("fog");
        }
        return moved;
    }

    /**
     * Makes a random move from all currently available moves or captures. has automatic promotion. does movepair of the hashmap so can make castles
     * @param isWhite which side the move is being made for
     * @return if attempt succesful
     */

    public static boolean makeRandomMove(boolean isWhite) {
        if (isWhite != whiteTurnToMove) {
            return false;
        }

        HashMap<MovePair, ArrayList<MovePair>> moves = new HashMap<>();

        for (Square[] row : chessBoard) {
            for (Square from : row) {
                if (!from.getOccupied() || from.getPiece().isWhite != isWhite) {
                    continue;
                }
                moves.putAll(from.getPiece().getValidMoves());
                moves.putAll(from.getPiece().getValidCaptures());
            }
        }

        if (moves.isEmpty()) {
            return false;
        }
        moves.entrySet().removeIf(entry ->
                !entry.getKey().from.getPiece().moveViableHash(entry.getValue()));
        MovePair chosen = new ArrayList<>(moves.keySet()).get(
                java.util.concurrent.ThreadLocalRandom.current().nextInt(moves.size()));
        MovePair[] sequence = moves.get(chosen).toArray(MovePair[]::new);
        boolean moved = attemptMove(sequence);
        if (moved && chosen.to.getOccupied() && chosen.to.getPiece() instanceof Pawn
                && (chosen.to.row == 0 || chosen.to.row == 7)) {
            promotePawn(chosen.to, new Queen(null, isWhite));
            if (ChessGame.getGUI() != null) {
                ChessGame.getGUI().refreshBoard();
            }
        }
        return moved;
    }

    /**
     * Gathers the arrays of boolean saying if each square is visible or not according to fog of war rules (if part of moves or captures)
     * @param isWhite visible for white
     * @return the array of booleans 8x8 chessboard for each square visible or not
     */
    public static boolean[][] getVisibleSquares(boolean isWhite) {
        boolean[][] visible = new boolean[8][8];

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = getSquare(row, col).getPiece();

                if (piece != null && piece.isWhite == isWhite) {
                    visible[row][col] = true;

                    for (MovePair square : piece.getValidMoves().keySet()) {
                        visible[square.to.row][square.to.col] = true;
                    }
                    for (MovePair square : piece.getValidCaptures().keySet()) {
                        visible[square.to.row][square.to.col] = true;
                    }
                }
            }
        }

        return visible;
    }

    /**
     * Performs an obvious move (capturing a piece) if able to, otherwise makes random move
     * @param isWhite is the player making the move white
     * @return if the attempt was succesful
     */
    public static boolean makeObviousMove(boolean isWhite) {
        if (isWhite != whiteTurnToMove) {
            return false;
        }

        HashMap<MovePair, ArrayList<MovePair>> moves = new HashMap<>();

        for (Square[] row : chessBoard) {
            for (Square from : row) {
                if (!from.getOccupied() || from.getPiece().isWhite != isWhite) {
                    continue;
                }
                moves.putAll(from.getPiece().getValidCaptures());
            }
        }

        if (moves.isEmpty()) {
            return makeRandomMove(isWhite);
        } else {
            MovePair move = new ArrayList<>(moves.keySet()).get(
                    // goofy line, this just picks a random move
                    java.util.concurrent.ThreadLocalRandom.current().nextInt(moves.size()));
            return attemptMove(moves.get(move).toArray(new MovePair[moves.get(move).toArray().length]));
        }
    }
    public static boolean isCheckmate(boolean whitePlayer) {
        Square kingSquare = getKingSquare(whitePlayer, chessBoard);
        if (kingSquare == null) {
            return false;
        }
        HashMap<MovePair, ArrayList<MovePair>> remainingMoves = kingSquare.getPiece().getValidMoves();
        for (int i = remainingMoves.size() - 1; i >= 0; i--) {
            if (isAttacked(remainingMoves.get(i).getFirst().to, whitePlayer)) {
                remainingMoves.remove(i);
            }
        }
        if (remainingMoves.isEmpty() && isCheck(whitePlayer)) {
            return true;
        }
        return false;
    }
    public static boolean checkThreeMoveRule() {
        Map<PositionSnapshot, Integer> counts = new HashMap<>();
        for (PositionSnapshot item : positionHistory) {
            int currentCount = counts.getOrDefault(item, 0) + 1;

            if (currentCount > 2) {
                return true;
            }

            counts.put(item, currentCount);
        }

        return false;
    }

    public static boolean undoTurn() {
        if (undoStack.isEmpty()) {
            return false;
        }
        do {
            redoStack.push(new BoardState());
            redoHistoryStack.push(currentHistoryNode);
            undoStack.pop().restore();
            currentHistoryNode = currentHistoryNode.parent;
        } while (!whiteTurnToMove && !undoStack.isEmpty());
        return true;
    }

    public static boolean redoTurn() {
        if (redoStack.isEmpty()) {
            return false;
        }
        do {
            undoStack.push(new BoardState());
            redoStack.pop().restore();
            currentHistoryNode = redoHistoryStack.pop();
        } while (!whiteTurnToMove && !redoStack.isEmpty());
        return true;
    }
    /**
     * The purpose of this method is to try to attempt an Array of moves (assumed to be combined by referencing through hash key).
     *     To do this it has to go through all moves in Array and check that the squares from and to are valid and also piece colors are not equivalent.
     *     Then it attempts to make all the moves. Additionally there is checks implemented for en passant, stalemate, gameOver. It updates the gui after making the move
     *     @return boolean true or false if making the array of moves was successful.
     *      @param moves is the Array of MovePair input.
     * */
    public static boolean attemptMove(MovePair ... moves) {
        if (gameEnded || moves.length == 0) {
            return false;
        }
        if (moves.length != 0) {
            printBoard();
        } else {
            return false;
        }
        BoardState beforeMove = new BoardState();
        boolean gameOver = false;
        System.out.println("Length:" + moves.length);
        for (MovePair pair : moves) {
            Square from = pair.from;
            Square to = pair.to;
            if (from.getPiece() instanceof Pawn || to.getOccupied()) {
                counter = 0;
            }
            System.out.println(
                    "Attempting move from (" + from.row + ", " + from.col + ") to (" + to.row + ", " + to.col + ")");
            if (from == null || to == null || from.getPiece() == null || from.getPiece().isWhite != whiteTurnToMove) {
                System.out.println(from.getOccupied());
                return false;
            }
            Piece piece = from.getPiece();
            if ((to.getOccupied() && to.getPiece().isWhite == piece.isWhite)) {
                return false;
            }

            System.out.println("Valid moves: " + piece.getValidMoves());
            for (MovePair m : piece.getValidMoves().keySet()) {
                System.out.println("Move: " + m.to.col + ", " + m.to.row);
            }

            if (!piece.getValidMoves().values().stream().anyMatch(list -> list != null && list.contains(pair)) && !piece
                    .getValidCaptures().values().stream().anyMatch(list -> list != null && list.contains(pair)))
                return false;
        }
        undoStack.push(beforeMove);
        redoStack.clear();
        redoHistoryStack.clear();
        positionHistory.add(new PositionSnapshot(chessBoard, whiteTurnToMove));
        boolean movingWhite = whiteTurnToMove;
        for (MovePair pair : moves) {
            Square from = pair.from;
            Square to = pair.to;
            Piece piece = from.getPiece();
            System.out.println("check 3");
            ChessGame.getGUI().getButton(piece.currentlyOn.row, piece.currentlyOn.col).setIcon(null);
            if (to.getOccupied()) {
                ChessGUI.playSound("src/sfx/capture.wav");
                if (to.getPiece().isWhite) {
                    whitePieces.remove(to.getPiece());
                }
                else {
                    blackPieces.remove(to.getPiece());
                }
                if (to.getPiece().type.equals("K")) {
                    gameOver = true;
                }
            }
            if (piece instanceof Pawn && from.col != to.col && !to.getOccupied()) {
                Square epCaptured = chessBoard[from.row][to.col];
                if (epCaptured.getOccupied()) {
                    ChessGUI.playSound("src/sfx/capture.wav");
                    Piece capturedPawn = epCaptured.getPiece();
                    if (capturedPawn.isWhite) {
                        whitePieces.remove(capturedPawn);
                    } else {
                        blackPieces.remove(capturedPawn);
                    }
                    capturedPawn.currentlyOn = null;
                    epCaptured.setPiece(null);
                    if (ChessGame.getGUI() != null) {
                        ChessGame.getGUI().getButton(epCaptured.row, epCaptured.col).setIcon(null);
                    }
                }
            }
            piece.moveTo(to);



            ImageIcon icon = new ImageIcon("src/images/pieces/missingno.png");
            String color = piece.isWhite ? "white" : "black";
            String type = switch (piece.getType()) {
                case "Q" -> "queen";
                case "B" -> "bishop";
                case "K" -> "king";
                case "N" -> "knight";
                case "R" -> "rook";
                case "P" -> "pawn";
                default -> "missingno";
            };
            icon = new ImageIcon("src/images/pieces/" + color + type + ".png");
            ChessGame.getGUI().getButton(piece.currentlyOn.row, piece.currentlyOn.col)
                    .setIcon(new ImageIcon(icon.getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
            boolean opponentHasLegalMove = false;
            for (Square[] row : chessBoard) {
                for (Square sq : row) {
                    if (sq.getOccupied() && sq.getPiece().isWhite == whiteTurnToMove) {
                        Piece p = sq.getPiece();
                        for (ArrayList<MovePair> seq : p.getValidMoves().values()) {
                            if (p.moveViableHash(seq)) {
                                opponentHasLegalMove = true;
                                break;
                            }
                        }
                        if (!opponentHasLegalMove) {
                            for (ArrayList<MovePair> seq : p.getValidCaptures().values()) {
                                if (p.moveViableHash(seq)) {
                                    opponentHasLegalMove = true;
                                    break;
                                }
                            }
                        }
                    }
                    if (opponentHasLegalMove) break;
                }
                if (opponentHasLegalMove) break;
            }

            if (gameOver) {
                gameEnded = true;
                ChessGame.getGUI().gameEnd(true, movingWhite);
            } else if (!opponentHasLegalMove) {
                gameEnded = true;
                if (isCheck(whiteTurnToMove)) {
                    ChessGame.getGUI().gameEnd(true, movingWhite);
                } else {
                    ChessGame.getGUI().gameEnd(false, false);
                }
            } else if (checkThreeMoveRule() || counter >= 100) {
                gameEnded = true;
                ChessGame.getGUI().gameEnd(false, false);
            }

        }
        for (Square[] r : chessBoard) {
            for (Square sq : r) {
                if (sq.getOccupied() && sq.getPiece().isWhite != movingWhite) {
                    sq.getPiece().justMadeFirstMove = false;
                }
            }
        }
        whiteTurnToMove = !whiteTurnToMove;
        StringBuilder moveLabel = new StringBuilder(movingWhite ? "White: " : "Black: ");
        for (int i = 0; i < moves.length; i++) {
            if (i > 0) {
                moveLabel.append(", ");
            }
            MovePair move = moves[i];
            moveLabel.append((char) ('a' + move.from.col)).append(8 - move.from.row)
                    .append("-")
                    .append((char) ('a' + move.to.col)).append(8 - move.to.row);
        }
        currentHistoryNode = new MoveHistoryNode(moveLabel.toString(), currentHistoryNode);
        currentHistoryNode.parent.children.add(currentHistoryNode);
        if (ChessGame.getGUI() != null) {
            ChessGame.getGUI().refreshMoveHistory();
        }

        if (gameOver) {
            ChessGame.getGUI().gameEnd(true, !whiteTurnToMove);
        }
        if (checkThreeMoveRule() || counter > 50) {
            ChessGame.getGUI().gameEnd(false, true);
        }
        printBoard();
        counter++;

        return true;

    }

    /**
     * Prints the board going line by line
     */
    public static void printBoard() {
        for (Square[] row : chessBoard) {
            for (Square s : row) {
                if (s.getOccupied()) {
                    System.out.print(s.getPiece().getType() + ((s.getPiece().isWhite ? "w" : "b")));
                } else {
                    System.out.print("XX");
                }
                System.out.print(" ");
            }
            System.out.println();
            System.out.println();
            System.out.println();
        }
    }

    /**
     * Promtoes a pawn on a square on to a Piece to.
     * @param on the square where the promotion happens
     * @param to the piece the pawn gets promoted to
     */
    public static void promotePawn(Square on, Piece to) {
        if (on.getPiece().isWhite) {
            whitePieces.remove(on.getPiece());
        }
        else {
            blackPieces.remove(on.getPiece());
        }
        on.getPiece().currentlyOn = null;
        on.setPiece(to);
        if (to.isWhite) {
            whitePieces.add(to);
        }
        else {
            blackPieces.add(to);
        }
        on.getPiece().currentlyOn = on;
    }

    /**
     * sets up the whole board. clears stacks, removes position history, game mode decision / shuffling for 960. sets the pieces in the correct spot.
     */
    public void populateBoard() {
        undoStack.clear();
        redoStack.clear();
        redoHistoryStack.clear();
        positionHistory.clear();
        possibleMoves.clear();
        whiteTurnToMove = true;
        counter = 0;
        historyRoot = new MoveHistoryNode("Game start", null);
        currentHistoryNode = historyRoot;

        List<Integer> numbers = new ArrayList<>();
        for (int i = 0; i <= 7; i++) {
            numbers.add(i);
        }

        if (ChessGame.chess960 == true) {
            Collections.shuffle(numbers, new Random());
        }

        System.out.println(numbers);
        System.err.println(ChessGame.chess960);

        for (Square square : this) {
            square.setPiece(null);
        }

        chessBoard[0][numbers.get(0)].setPiece(new Rook(getSquare(0, numbers.get(0)), false));
        chessBoard[0][numbers.get(1)].setPiece(new Knight(getSquare(0, numbers.get(1)), false));
        chessBoard[0][numbers.get(2)].setPiece(new Bishop(getSquare(0, numbers.get(2)), false));
        chessBoard[0][numbers.get(3)].setPiece(new Queen(getSquare(0, numbers.get(3)), false));
        chessBoard[0][numbers.get(4)].setPiece(new King(getSquare(0, numbers.get(4)), false));
        chessBoard[0][numbers.get(5)].setPiece(new Bishop(getSquare(0, numbers.get(5)), false));
        chessBoard[0][numbers.get(6)].setPiece(new Knight(getSquare(0, numbers.get(6)), false));
        chessBoard[0][numbers.get(7)].setPiece(new Rook(getSquare(0, numbers.get(7)), false));

        for (int col = 0; col < 8; col++) {
            chessBoard[1][col].setPiece(new Pawn(getSquare(1, col), false));
        }

        for (int col = 0; col < 8; col++) {
            chessBoard[6][col].setPiece(new Pawn(getSquare(6, col), true));
        }

        // White back row
        chessBoard[7][numbers.get(0)].setPiece(new Rook(getSquare(7, numbers.get(0)), true));
        chessBoard[7][numbers.get(1)].setPiece(new Knight(getSquare(7, numbers.get(1)), true));
        chessBoard[7][numbers.get(2)].setPiece(new Bishop(getSquare(7, numbers.get(2)), true));
        chessBoard[7][numbers.get(3)].setPiece(new Queen(getSquare(7, numbers.get(3)), true));
        chessBoard[7][numbers.get(4)].setPiece(new King(getSquare(7, numbers.get(4)), true));
        chessBoard[7][numbers.get(5)].setPiece(new Bishop(getSquare(7, numbers.get(5)), true));
        chessBoard[7][numbers.get(6)].setPiece(new Knight(getSquare(7, numbers.get(6)), true));
        chessBoard[7][numbers.get(7)].setPiece(new Rook(getSquare(7, numbers.get(7)), true));
        for (int y = 0; y < 2; y++) {
            for (int x = 0; x < 8; x++) {
                blackPieces.add(chessBoard[y][x].getPiece());
            }
        }
        for (int y = 7; y > 5; y--) {
            for (int x = 0; x < 8; x++) {
                whitePieces.add(chessBoard[y][x].getPiece());
            }
        }

    }

    public int getLevel() {
        return level;
    }

    /**
     * This move is to interact with chess engines made by others. It generates a FEN (notation) setup of the board.
     * @return the FEN of the board
     */
    public String getFEN() {

        StringBuilder fen = new StringBuilder();

        for (int row = 0; row < 8; row++) {

            int emptySquares = 0;

            for (int col = 0; col < 8; col++) {

                Square square = chessBoard[row][col];

                if (!square.getOccupied()) {
                    emptySquares++;
                } else {

                    if (emptySquares > 0) {
                        fen.append(emptySquares);
                        emptySquares = 0;
                    }

                    Piece piece = square.getPiece();

                    char symbol = getFENSymbol(piece);

                    fen.append(symbol);
                }
            }

            if (emptySquares > 0) {
                fen.append(emptySquares);
            }

            if (row < 7) {
                fen.append("/");
            }
        }

        fen.append(" b KQkq - 0 1");

        return fen.toString();
    }

    private char getFENSymbol(Piece piece) {

        char symbol;
        System.out.println("Piece type: " + piece.getType());
        symbol = switch (piece.getType()) {
            case "K" -> 'k';
            case "Q" -> 'q';
            case "R" -> 'r';
            case "B" -> 'b';
            case "N" -> 'n';
            case "P" -> 'p';
            default -> throw new IllegalArgumentException("Unknown piece type");
        };

        return piece.isWhite
                ? Character.toUpperCase(symbol)
                : symbol;
    }

    /**
     * Sees what move stockfish would make with the current fen position, parses its response, and attempts the move. Checks for promotion, castling added.
     * Castling uses getMove()
     * @param isWhite if stockfish is playing for white
     * @param engineLevel the level the chess engine is set to
     * @return
     */
    public boolean stockfishMove(boolean isWhite, int engineLevel) {
        if (isWhite != whiteTurnToMove) {
            return false;
        }
        String fen = getFEN();
        // java isnt a real language how does this work ;-;

        try {
            String bestMove = ChessGame.engine.getBestMove(fen, engineLevel);
            System.out.println(getSquare(bestMove.charAt(0) - 'a', (bestMove.charAt(1) - 'a' + '0')).getPiece());
            updateMoveSet();
            if (!attemptMove(ChessBoard.getMoves(new MovePair(
                    getSquare((8 - (bestMove.charAt(1) - '0')), (bestMove.charAt(0) - 'a')),
                    getSquare(8 - (bestMove.charAt(3) - '0'), (bestMove.charAt(2) - 'a')))).toArray(MovePair[]::new))) {
                return false;
            }
            if (bestMove.length() > 4) {
                Piece piece;
                String type = switch (bestMove.charAt(4)) {
                    case 'q' -> {
                        piece = new Queen(getSquare(8 - (bestMove.charAt(3) - '0'), (bestMove.charAt(2) - 'a')),
                                isWhite);
                        yield "queen";
                    }
                    case 'r' -> {
                        piece = new Rook(getSquare(8 - (bestMove.charAt(3) - '0'), (bestMove.charAt(2) - 'a')),
                                isWhite);
                        yield "rook";
                    }
                    case 'b' -> {
                        piece = new Bishop(getSquare(8 - (bestMove.charAt(3) - '0'), (bestMove.charAt(2) - 'a')),
                                isWhite);
                        yield "bishop";
                    }
                    case 'n' -> {
                        piece = new Knight(getSquare(8 - (bestMove.charAt(3) - '0'), (bestMove.charAt(2) - 'a')),
                                isWhite);
                        yield "knight";
                    }
                    default -> throw new IllegalArgumentException("Unknown piece type");
                };
                promotePawn(getSquare(8 - (bestMove.charAt(3) - '0'), (bestMove.charAt(2) - 'a')), piece);
                ChessGame.getGUI().getButton(8 - (bestMove.charAt(3) - '0'), (bestMove.charAt(2) - 'a'))
                        .setIcon(new ImageIcon(
                                (new ImageIcon("src/images/pieces/" + (isWhite ? "white" : "black") + type + ".png"))
                                        .getImage()
                                        .getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

    public void setLevel(int level) {
        this.level = level;
    }

}
