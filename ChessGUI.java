import java.awt.*;
import java.util.ArrayList;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.swing.*;

public class ChessGUI extends JFrame {

    private static JButton[][] buttons = new JButton[8][8];
    private static Square clickedSquare = null;
    private static final Icon BLANK = new ImageIcon(new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB));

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
                        if (clickedSquare.getOccupied()&& clickedSquare.getPiece().isWhite) {
                            playSound("src/sfx/generic.wav");
                            for (Square validCapture : clickedSquare.getPiece().getValidCaptures().keySet().stream().map(m -> m.to).toList()) {
                                buttons[validCapture.row][validCapture.col].setBackground(Color.RED);
                            }
                            for (Square validMoves : clickedSquare.getPiece().getValidMoves().keySet().stream().map(m -> m.to).toList()) {
                                buttons[validMoves.row][validMoves.col].setBackground(new Color(0, 0, 125));
                            }
                        }
                    } else {
                        ChessBoard.updateMoveSet();
                        System.out.println("Clicked square: " + clickedSquare.row + ", " + clickedSquare.col);
                        boolean playerMoved = ChessBoard.attemptMove(ChessBoard.getMoves(new MovePair(clickedSquare,
                                ChessBoard.getSquare(finalRow, finalCol))).toArray(MovePair[]::new));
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

                    if (playerMoved) {
                            board.computerMove(false, board.getLevel());
                        }
                        if (ChessGame.fogOfWar) {
                            createFog(ChessBoard.getVisibleSquares(true));
                        }

                    }
                });
                buttons[row][col] = square;
                chessPanel.add(square);
            }
        }

        add(chessPanel);

        setVisible(true);
        if (ChessGame.fogOfWar) {
            createFog(ChessBoard.getVisibleSquares(true));
        }
    }

    public JButton getButton(int x, int y) {
        return buttons[x][y];
    }

    public void gameEnd(boolean whiteWin) {
        System.out.println("Playing we!");
        if (whiteWin) {
            playSound("src/sfx/win.wav");
            JOptionPane.showMessageDialog(this, "You Win!");
        } else {
            playSound("src/sfx/lose.wav");
            JOptionPane.showMessageDialog(this, "You Lose...");
        }
        ChessGame.returnToTitle();
    }

    public static void playSound(String filePath) {
        try {
            AudioInputStream audio = AudioSystem.getAudioInputStream(new File(filePath));
            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            clip.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void createFog(boolean[][] squares) {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                JButton b = buttons[i][j];

                if (b.getClientProperty("normalBg") == null) {
                    b.putClientProperty("normalBg", b.getBackground());
                }

                if (!squares[i][j]) {
                    b.setDisabledIcon(BLANK);
                    b.setEnabled(false);
                    b.setOpaque(true);
                    b.setBackground(new Color(182, 190, 156));
                } else {
                    b.setEnabled(true);
                    b.setBackground((Color) b.getClientProperty("normalBg"));
                }
            }
        }
    }
}