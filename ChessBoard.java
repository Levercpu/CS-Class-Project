import java.awt.*;
import java.util.*;
import javax.swing.*;

import java.awt.*;
import java.util.List;

class PositionSnapshot {
    public Square[][] chessBoard;
    public boolean whiteToMove;
    public PositionSnapshot(Square[][] chessBoard, boolean whiteToMove) {
        this.chessBoard = chessBoard;
        this.whiteToMove = whiteToMove;
    }
    @Override
    public boolean equals(Object o) {
        PositionSnapshot other = (PositionSnapshot) o;
        if (other.whiteToMove != whiteToMove) {
            return false;
        }
        for (int i=0; i<8; i++) {
            for (int j=0; j<8; j++) {
                if (!chessBoard[i][j].getOccupied() || other.chessBoard[i][j].getOccupied() || !Objects.equals(chessBoard[i][j].getPiece().type, other.chessBoard[i][j].getPiece().type) ||  !chessBoard[i][j].getPiece().isWhite == other.chessBoard[i][j].getPiece().isWhite) {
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

public class ChessBoard {

    private static Square[][] chessBoard = new Square[8][8];
    public static Square[][] getBoard = chessBoard;
    private Square[][] empty = new Square[8][8];
    private int level;
    private static boolean whiteTurnToMove = true;
    private static HashMap<MovePair, ArrayList<MovePair>> possibleMoves = new HashMap<>();
    private static int counter = 0;
    public static ArrayList<PositionSnapshot> positionHistory = new ArrayList<>();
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
    public static void updateMoveSet(boolean isWhite) {
        possibleMoves.clear();
        for (Square[] row: chessBoard) {
            for (Square square: row) {
                if (square.getOccupied()) {
                    possibleMoves.putAll(square.getPiece().getValidMoves());
                    possibleMoves.putAll(square.getPiece().getValidCaptures());
                    if (square.getPiece().isWhite != isWhite) {
                        square.getPiece().justMadeFirstMove = false;
                    }
                }
            }
        }
    }

    public static ArrayList<MovePair> getMoves(MovePair movePair) {
        for (MovePair pair: possibleMoves.keySet()) {
            if (pair.equals(movePair)) {
                return possibleMoves.get(pair);
            }
        }
        return new ArrayList<>();
    }
    public static boolean isValidSquareCoords(int row, int col, boolean wantOccupied, boolean okayIfAttacked, boolean isWhite) {
        return row <= 7 && row >= 0 && col <= 7 && col >= 0 && getSquareOccupied(row, col) == wantOccupied
                && (!wantOccupied || isWhite != getSquare(row, col).getPiece().isWhite);
    }


    public static void addUnified(HashMap<MovePair, ArrayList<MovePair>> list, Square currentlyOn, int row, int col, boolean wantOccupied,
                                  boolean okayIfAttacked, boolean isWhite, boolean okayInCheck, Square[][] board) {
        if (isValidSquareCoords(row, col, wantOccupied, okayIfAttacked, isWhite) && (okayInCheck || currentlyOn.getPiece().moveViable(board[row][col]))) {
            ArrayList<MovePair> arrayList = new ArrayList<>();
            arrayList.add(new MovePair(currentlyOn, board[row][col]));
            list.put(new MovePair(currentlyOn, board[row][col]), arrayList);
        }
    }
    public static void addUnified(HashMap<MovePair, ArrayList<MovePair>> list, Square currentlyOn, int row, int col, boolean wantOccupied,
                                  boolean okayIfAttacked, boolean isWhite, boolean okayInCheck) {
        addUnified(list,currentlyOn,row,col,wantOccupied,okayIfAttacked,isWhite,true,chessBoard);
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
        return isAttacked(square, whitePlayer, chessBoard);
    }
    public static boolean isAttacked(Square square, boolean whitePlayer, Square[][] board) {
        for (Square[] row : board) {
            for (Square sq : row) {
                if (!sq.equals(square)) {
                    if (sq.getOccupied()) {
                        Piece p = sq.getPiece();
                        if (p.isWhite != whitePlayer && p.getAttacksPinned(board).containsKey(new MovePair(sq,square))) {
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

    public static boolean isAttackedOrWillBe(Square square, boolean whitePlayer) {
        for (Square[] row : chessBoard) {
            for (Square sq : row) {
                if (!sq.equals(square)) {
                    if (sq.getOccupied()) {
                        Piece p = sq.getPiece();
                        if (p.isWhite != whitePlayer) {
                            if (p instanceof King) {
                                if (Math.abs(sq.row - square.row) <= 1 && Math.abs(sq.col - square.col) <= 1)
                                    return true;
                            } else {
                                if (p.getValidNextTurnCaptures().keySet().stream().map(m->m.to).toList().contains(square)) {
                                    return true;
                                }
                            }
                        }
                    }
                }
            }
        }
        return false;
    }
    public static Square getKingSquare(boolean whitePlayer) {
        Square kingSquare = null; // yeah so the chess board doesn't know where the king is so it has to search
        // for it every time

        for (Square[] row : chessBoard) {
            for (Square sq : row) {
                if (sq.getOccupied()) {
                    if (sq.getPiece() instanceof King
                            && (whitePlayer ? sq.getPiece().isWhite : !sq.getPiece().isWhite)) {
                        kingSquare = sq;
                    }
                }
            }
        }
        return null;
    }

    public static boolean isCheck(boolean whitePlayer) {
        return isCheck(whitePlayer, chessBoard);
    }
    // TODO: new thing look
    public static boolean isCheck(boolean whitePlayer, Square[][] board) {
        Square kingSquare = getKingSquare(whitePlayer);
        if (kingSquare == null) {
            return false;
        }
        return isAttacked(kingSquare, whitePlayer, board);
    }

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

    public static boolean makeRandomMove(boolean isWhite) {
        if (isWhite != whiteTurnToMove) {
            return false;
        }

        HashMap<MovePair,ArrayList<MovePair>> moves = new HashMap<>();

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

        MovePair move = new ArrayList<>(moves.keySet()).get(
                // goofy ahh line, this just picks a random move
                java.util.concurrent.ThreadLocalRandom.current().nextInt(moves.size()));
        return attemptMove(moves.get(move).toArray(new MovePair[moves.get(move).toArray().length]));
    }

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
        Square kingSquare = getKingSquare(whitePlayer);
        if (kingSquare == null) {
            return false;
        }
        HashMap<MovePair,ArrayList<MovePair>> remainingMoves = kingSquare.getPiece().getValidMoves();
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

    public static boolean attemptMove(MovePair ... moves) {
        if (moves.length != 0) {
            printBoard();
        }
        boolean gameOver = false;
        System.out.println("Length:" + moves.length);
        if (moves.length == 0) {
            return false;
        }
        for (MovePair pair: moves) {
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

            if (!piece.getValidMoves().values().stream().anyMatch(list -> list != null && list.contains(pair)) && !piece.getValidCaptures().values().stream().anyMatch(list -> list != null && list.contains(pair)))
                return false;
        }
        positionHistory.add(new PositionSnapshot(chessBoard,whiteTurnToMove));
        for (MovePair pair: moves) {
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
            boolean isCornered = true; // TODO: not actually todo but this is new
            for (Piece p : piece.isWhite ? blackPieces : whitePieces) {
                Collection<ArrayList<MovePair>> a = new ArrayList<>(p.getValidMoves().values());
                a.addAll(p.getValidCaptures().values());
                for (ArrayList<MovePair> cPrevention : a) { // cPrevention for checkmate prevention
                    if (p.moveViableHash(cPrevention)) {
                        isCornered = false;
                    }
                }
            }
            if (isCornered) {
                if (isCheck(!piece.isWhite)) {
                    ChessGame.getGUI().gameEnd(true, whiteTurnToMove);
                }
                else {
                    ChessGame.getGUI().gameEnd(false, true);
                }
            }

        }
        whiteTurnToMove = !whiteTurnToMove;

        if (gameOver) {
                ChessGame.getGUI().gameEnd(true,!whiteTurnToMove);
        }
        if (checkThreeMoveRule() || counter > 50) {
            ChessGame.getGUI().gameEnd(false,true);
        }
        printBoard();
        counter++;

        return true;

    }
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
    public static void promotePawn(Square on, Piece to) {
        if (on.getPiece().isWhite) {
            whitePieces.remove(on.getPiece());
        }
        else {
            blackPieces.remove(on.getPiece());
        }
        on.getPiece().currentlyOn=null;
        on.setPiece(to);
        if (to.isWhite) {
            whitePieces.add(to);
        }
        else {
            blackPieces.add(to);
        }
        on.getPiece().currentlyOn=on;
    }

    public void populateBoard() {

        List<Integer> numbers = new ArrayList<>();
        for (int i = 0; i <= 7; i++) {
            numbers.add(i);
        }

        if (ChessGame.chess960 == true) {
            Collections.shuffle(numbers, new Random());
        }

        System.out.println(numbers);
        System.err.println(ChessGame.chess960);

        for (Square[] squares : chessBoard) {
            for (int j = 0; j < squares.length; j++) {
                squares[j].setPiece(null);
            }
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

    public boolean stockfishMove(boolean isWhite, int engineLevel) {
        if (isWhite != whiteTurnToMove) {
            return false;
        }
        String fen = getFEN();
        // java isnt a real language how does this work ;-;

        try {
            String bestMove = ChessGame.engine.getBestMove(fen, engineLevel);
            System.out.println(getSquare(bestMove.charAt(0) - 'a', (bestMove.charAt(1) - 'a' + '0')).getPiece());
            updateMoveSet(isWhite);
            attemptMove(ChessBoard.getMoves(new MovePair(
                    getSquare((8 - (bestMove.charAt(1) - '0')), (bestMove.charAt(0) - 'a')),
                    getSquare(8 - (bestMove.charAt(3) - '0'), (bestMove.charAt(2) - 'a')))).toArray(MovePair[]::new));
            if (bestMove.length() > 4) {
                Piece piece;
                String type = switch (bestMove.charAt(4)) {
                    case 'q' -> {
                        piece = new Queen(getSquare(8 - (bestMove.charAt(3) - '0'), (bestMove.charAt(2) - 'a')), isWhite);
                        yield "queen";
                    }
                    case 'r' -> {
                        piece = new Rook(getSquare(8 - (bestMove.charAt(3) - '0'), (bestMove.charAt(2) - 'a')), isWhite);
                        yield "rook";
                    }
                    case 'b' -> {
                        piece = new Bishop(getSquare(8 - (bestMove.charAt(3) - '0'), (bestMove.charAt(2) - 'a')), isWhite);
                        yield "bishop";
                    }
                    case 'n' -> {
                        piece = new Knight(getSquare(8 - (bestMove.charAt(3) - '0'), (bestMove.charAt(2) - 'a')), isWhite);
                        yield "knight";
                    }
                    default -> throw new IllegalArgumentException("Unknown piece type");
                };
                promotePawn(getSquare(8 - (bestMove.charAt(3) - '0'), (bestMove.charAt(2) - 'a')),piece);
                ChessGame.getGUI().getButton(8 - (bestMove.charAt(3) - '0'),(bestMove.charAt(2) - 'a')).setIcon(new ImageIcon((new ImageIcon("src/images/pieces/" + (isWhite ? "white" : "black") + type + ".png")).getImage()
                        .getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return true;
    }

    public void setLevel(int level) {
        this.level = level;
    }

}
