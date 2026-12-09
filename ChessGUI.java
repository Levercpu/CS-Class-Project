import javax.swing.*;

import java.awt.*;
import java.util.ArrayList;

public class ChessGUI extends JFrame {

    private JButton[][] buttons = new JButton[8][8];
    private static Square clickedSquare = null;
    public ChessGUI(ChessBoard board) {

        setTitle("Chess CS2103");
        setSize(1000, 1000);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel chessPanel = new JPanel(new GridLayout(8, 8));

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {

                JButton square = new JButton();

                square.setFont(new Font("SansSerif", Font.PLAIN, 39));
                if ((row + col) % 2 == 1) {
                    square.setBackground(new Color(125, 148, 93));
                } else {
                    square.setBackground(new Color(238, 238, 213));
                }
                if (board.getSquare(row, col).getOccupied()) {

                    ImageIcon icon = new ImageIcon("src/images/pieces/missingno.png");
                    Piece piece = board.getSquare(row, col).getPiece();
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
                    square.setIcon(new ImageIcon(icon.getImage()
                            .getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
                }
                int finalRow = row;
                int finalCol = col;
                square.addActionListener(e -> {
                    if (clickedSquare==null) {
                        clickedSquare = ChessBoard.getSquare(finalRow, finalCol);
                        if (clickedSquare.getOccupied()) {
                            for (Square validCapture : clickedSquare.getPiece().getValidCaptures().keySet().stream().map(m -> m.to).toList()) {
                                buttons[validCapture.row][validCapture.col].setBackground(new Color(255, 0, 0));
                            }
                            for (Square validMoves : clickedSquare.getPiece().getValidMoves().keySet().stream().map(m -> m.to).toList()) {
                                buttons[validMoves.row][validMoves.col].setBackground(new Color(0, 0, 255));
                            }
                        }
                    } else {
                        ChessBoard.updateMoveSet();
                        ChessBoard.attemptMove(ChessBoard.getMoves(new MovePair(clickedSquare,ChessBoard.getSquare(finalRow,finalCol))).toArray(MovePair[]::new));
                        clickedSquare = null;
                        for (int row2 = 0; row2 < 8; row2++) {
                            for (int col2 = 0; col2 < 8; col2++) {
                                if ((row2 + col2) % 2 == 1) {
                                    buttons[row2][col2].setBackground(new Color(125, 148, 93));
                                } else {
                                    buttons[row2][col2].setBackground(new Color(238, 238, 213));
                                }
                            }
                        }

                    }
                });
                buttons[row][col] = square;
                chessPanel.add(square);
            }
        }

        add(chessPanel);

        setVisible(true);
    }
    public JButton getButton(int x, int y) {
        return buttons[x][y];
    }

}