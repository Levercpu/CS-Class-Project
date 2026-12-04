import java.util.ArrayList;
import javax.swing.*;

import java.awt.*;

public class ChessBoard {

    private static Square[][] chessBoard = new Square[8][8];
    private static boolean whiteTurnToMove = true;
    static {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                chessBoard[i][j] = new Square(i, j);
            }
        }
    }

    public static boolean getSquareOccupied(int i1, int i2) {
        return chessBoard[i1][i2].getOccupied();
    }

    public static Square getSquare(int i1, int i2) {
        return chessBoard[i1][i2];
    }
    public static boolean isAttacked(Square square, boolean whitePlayer) {
        for (Square[] row : chessBoard) {
            for (Square sq : row) {
                if (sq.getOccupied()) {
                    Piece p = sq.getPiece();
                    if (p.isWhite != whitePlayer && p.getValidCaptures().contains(square)) {
                        return true;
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
        ArrayList<Square> remainingMoves = kingSquare.getPiece().getValidMoves();
        for (int i = remainingMoves.size() - 1; i >= 0; i--) {
            if (isAttacked(remainingMoves.get(i), whitePlayer)) {
                remainingMoves.remove(i);
            }
        }
        if (remainingMoves.isEmpty() && isCheck(whitePlayer)) {
            return true;
        }
        return false;
    }

    public static boolean attemptMove(Square from, Square to) {
        if (from == null || to == null || from.getPiece() == null || from.getPiece().isWhite != whiteTurnToMove) {
            return false;
        }
        System.out.println("check 1");
        Piece piece = from.getPiece();
        if (to.getOccupied() || (to.getOccupied() ? to.getPiece().isWhite == piece.isWhite : false)) {
            return false;
        }
        System.out.println("check 2");
        System.out.println("Rook pos: " + piece.currentlyOn.x + "," + piece.currentlyOn.y);
        System.out.println("Valid moves: " + piece.getValidMoves());
        for (Square sq : piece.getValidMoves()) {
            System.out.println("Move: " + sq.y + ", " + sq.x);
        }
        System.out.println("Target 'to': " + to.y + ", " + to.x);
        if (piece.getValidMoves().contains(to) || piece.getValidCaptures().contains(to)) {
            System.out.println("check 3");
            ChessGame.getGUI().getButton(piece.currentlyOn.x, piece.currentlyOn.y).setIcon(null);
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
            ChessGame.getGUI().getButton(piece.currentlyOn.x, piece.currentlyOn.y).setIcon(new ImageIcon(icon.getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH)));

            whiteTurnToMove = !whiteTurnToMove;
            return true;
            // TODO: change the above so that it accounts for pawn movement rules
        }
        return false;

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

//         for (int col = 0; col < 8; col++) {
//         chessBoard[1][col].setPiece(new Pawn(getSquare(1, col), false));
//         }
//
//         for (int col = 0; col < 8; col++) {
//         chessBoard[6][col].setPiece(new Pawn(getSquare(6, col), true));
//         }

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
