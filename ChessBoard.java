import java.util.ArrayList;
import javax.swing.*;

import java.awt.*;
import java.util.HashMap;

public class ChessBoard {

    private static Square[][] chessBoard = new Square[8][8];
    private static boolean whiteTurnToMove = true;
    private static HashMap<MovePair, ArrayList<MovePair>> possibleMoves = new HashMap<>();
    static {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                chessBoard[row][col] = new Square(row, col);
            }
        }
    }
    public static void updateMoveSet() {
        possibleMoves.clear();
        for (Square[] row: chessBoard) {
            for (Square square: row) {
                if (square.getOccupied()) {
                    possibleMoves.putAll(square.getPiece().getValidMoves());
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
                && (!wantOccupied || isWhite != getSquare(row, col).getPiece().isWhite) && (okayIfAttacked || !isAttackedOrWillBe(getSquare(row,col), isWhite));
    }
    public static boolean isValidSquareCoords(Square square, boolean wantOccupied, boolean okayIfAttacked, boolean isWhite) {
        return isValidSquareCoords(square.row, square.col, wantOccupied, okayIfAttacked, isWhite);
    }
    public static void addIfValid(HashMap<MovePair, ArrayList<MovePair>> list, Square currentlyOn, int row, int col, boolean wantOccupied, boolean okayIfAttacked, boolean isWhite) {
        if (isValidSquareCoords(row,col,wantOccupied, okayIfAttacked,isWhite)) {
            ArrayList<MovePair> arrayList = new ArrayList<>();
            arrayList.add(new MovePair(currentlyOn, ChessBoard.getSquare(row,col)));
            list.put(new MovePair(currentlyOn, ChessBoard.getSquare(row,col)),arrayList);
        }
    }
    public static void addIfValid(HashMap<MovePair, ArrayList<MovePair>> list, Square currentlyOn, Square square, boolean wantOccupied, boolean okayIfAttacked, boolean isWhite) {
        if (isValidSquareCoords(square,wantOccupied, okayIfAttacked,isWhite)) {
            ArrayList<MovePair> arrayList = new ArrayList<>();
            arrayList.add(new MovePair(currentlyOn, square));
            list.put(new MovePair(currentlyOn, square), arrayList);
        }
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
        for (Square[] row : chessBoard) {
            for (Square sq : row) {
                if (!sq.equals(square)) {
                    if (sq.getOccupied()) {
                        Piece p = sq.getPiece();
                        if (p.isWhite != whitePlayer && p.getValidCaptures().containsKey(new MovePair(p.currentlyOn,square))) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }
    public static boolean isAttacked(int row, int col, boolean whitePlayer) {
        return isAttacked(getSquare(row,col),whitePlayer);
    }
    public static boolean isAttackedOrWillBe(Square square, boolean whitePlayer) {
        for (Square[] row : chessBoard) {
            for (Square sq : row) {
                if (!sq.equals(square)) {
                    if (sq.getOccupied()) {
                        Piece p = sq.getPiece();
                        if (p.isWhite !=whitePlayer) {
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
    public static boolean isCheck(boolean whitePlayer) {
        Square kingSquare = null; // yeah so the chess board doesn't know where the king is so it has to search for it every time

        for (Square[] row : chessBoard) {
            for (Square sq : row) {
                if (sq.getOccupied()) {
                    if (sq.getPiece() instanceof King && (whitePlayer ? sq.getPiece().isWhite : !sq.getPiece().isWhite)) {
                        kingSquare = sq;
                    }
                }
            }
        }
        if (kingSquare == null) {
            return false;
        }
        return isAttacked(kingSquare, whitePlayer);
    }
    public static boolean isCheckmate(boolean whitePlayer) {
        Square kingSquare = null; // yeah so the chess board doesn't know where the king is so it has to search for it every time

        for (Square[] row : chessBoard) {
            for (Square sq : row) {
                if (sq.getOccupied()) {
                    if (sq.getPiece() instanceof King && (whitePlayer ? sq.getPiece().isWhite : !sq.getPiece().isWhite)) {
                        kingSquare = sq;
                    }
                }
            }
        }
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

    public static boolean attemptMove(MovePair ... moves) {
        for (MovePair pair: moves) {
            Square from = pair.from;
            Square to = pair.to;
            if (from == null || to == null || from.getPiece() == null || from.getPiece().isWhite != whiteTurnToMove) {
                return false;
            }
            System.out.println("check 1");
            Piece piece = from.getPiece();
            if ((to.getOccupied() && to.getPiece().isWhite == piece.isWhite)) {
                return false;
            }
            System.out.println("check 2");
            System.out.println("Rook pos: " + piece.currentlyOn.row + "," + piece.currentlyOn.col);
            System.out.println("Valid moves: " + piece.getValidMoves());
            for (MovePair m : piece.getValidMoves().keySet()) {
                System.out.println("Move: " + m.to.col + ", " + m.to.row);
            }
            System.out.println("Target 'to': " + to.col + ", " + to.row);
            if (!piece.getValidMoves().values().stream().anyMatch(list -> list != null && list.contains(pair)) && !piece.getValidCaptures().values().stream().anyMatch(list -> list != null && list.contains(pair)))
                return false;
        }
        for (MovePair pair: moves) {
            Square from = pair.from;
            Square to = pair.to;
            Piece piece = from.getPiece();
            System.out.println("check 3");
            ChessGame.getGUI().getButton(piece.currentlyOn.row, piece.currentlyOn.col).setIcon(null);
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
            ChessGame.getGUI().getButton(piece.currentlyOn.row, piece.currentlyOn.col).setIcon(new ImageIcon(icon.getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH)));


        }
        whiteTurnToMove = !whiteTurnToMove;

        return true;

    }

    public void populateBoard() {
        chessBoard[0][0].setPiece(new Rook(getSquare(0, 0), false));
         chessBoard[0][1].setPiece(new Knight(getSquare(0, 1), false));
        chessBoard[0][2].setPiece(new Bishop(getSquare(0, 2), false));
        chessBoard[0][3].setPiece(new Queen(getSquare(0, 3), false));
         chessBoard[0][4].setPiece(new King(getSquare(0, 4), false));
        chessBoard[0][5].setPiece(new Bishop(getSquare(0, 5), false));
         chessBoard[0][6].setPiece(new Knight(getSquare(0, 6), false));
        chessBoard[0][7].setPiece(new Rook(getSquare(0, 7), false));

         for (int col = 0; col < 8; col++) {
         chessBoard[1][col].setPiece(new Pawn(getSquare(1, col), false));
         }

         for (int col = 0; col < 8; col++) {
         chessBoard[6][col].setPiece(new Pawn(getSquare(6, col), true));
         }

        // White back row
        chessBoard[7][0].setPiece(new Rook(getSquare(7, 0), true));
         chessBoard[7][1].setPiece(new Knight(getSquare(7, 1), true));
        chessBoard[7][2].setPiece(new Bishop(getSquare(7, 2), true));
        chessBoard[7][3].setPiece(new Queen(getSquare(7, 3), true));
         chessBoard[7][4].setPiece(new King(getSquare(7, 4), true));
        chessBoard[7][5].setPiece(new Bishop(getSquare(7, 5), true));
         chessBoard[7][6].setPiece(new Knight(getSquare(7, 6), true));
        chessBoard[7][7].setPiece(new Rook(getSquare(7, 7), true));
    }
}
