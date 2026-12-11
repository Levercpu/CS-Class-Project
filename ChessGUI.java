import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.swing.*;

public class ChessGUI extends JFrame {

    private static JButton[][] buttons = new JButton[8][8];
    private static Square clickedSquare = null;
    private static final Icon BLANK = new ImageIcon(new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB));
    private boolean promoting = false;
    private int promotingCol;
    private boolean promotingWhite;
    private final JTree moveHistoryTree = new JTree(ChessBoard.getMoveHistoryTree());

    public ChessGUI(ChessBoard board) {

        setTitle("Chess CS2103");
        setSize(1250, 1000);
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
                AtomicBoolean playerMoved = new AtomicBoolean(false);
                square.addActionListener(e -> {
                    if (!promoting) {
                        if (clickedSquare == null) {
                            clickedSquare = ChessBoard.getSquare(finalRow, finalCol);
                            if (clickedSquare.getOccupied() && clickedSquare.getPiece().isWhite) {
                                playSound("src/sfx/generic.wav");
                                for (Square validCapture : clickedSquare.getPiece().getValidCaptures().keySet().stream()
                                        .map(m -> m.to).toList()) {
                                    buttons[validCapture.row][validCapture.col].setBackground(Color.RED);
                                }
                                for (Square validMoves : clickedSquare.getPiece().getValidMoves().keySet().stream()
                                        .map(m -> m.to).toList()) {
                                    buttons[validMoves.row][validMoves.col].setBackground(new Color(0, 0, 125));
                                }
                            }
                        } else {
                            ChessBoard.updateMoveSet();
                            if (!playerMoved.get()) {
                                System.out.println("Clicked square: " + clickedSquare.row + ", " + clickedSquare.col);
                                boolean white = clickedSquare.getPiece().isWhite;
                                playerMoved.set(ChessBoard.attemptMove(ChessBoard.getMoves(new MovePair(clickedSquare,
                                        ChessBoard.getSquare(finalRow, finalCol))).toArray(MovePair[]::new)));

                                if (((white && finalRow == 0) || (!white && finalRow == 7))
                                        && ChessBoard.getSquare(finalRow, finalCol).getPiece() instanceof Pawn
                                        && !promoting) {
                                    promoting = true;
                                    promotingCol = finalCol;
                                    promotingWhite = white;
                                    playerMoved.set(false);
                                    buttons[finalRow][finalCol].setIcon(new ImageIcon((new ImageIcon(
                                            "src/images/pieces/" + (white ? "white" : "black") + "queen" + ".png"))
                                            .getImage()
                                            .getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
                                    buttons[finalRow + (white ? 1 : -1)][finalCol].setIcon(new ImageIcon((new ImageIcon(
                                            "src/images/pieces/" + (white ? "white" : "black") + "knight" + ".png"))
                                            .getImage()
                                            .getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
                                    buttons[finalRow + (white ? 2 : -2)][finalCol].setIcon(new ImageIcon((new ImageIcon(
                                            "src/images/pieces/" + (white ? "white" : "black") + "rook" + ".png"))
                                            .getImage()
                                            .getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
                                    buttons[finalRow + (white ? 3 : -3)][finalCol].setIcon(new ImageIcon((new ImageIcon(
                                            "src/images/pieces/" + (white ? "white" : "black") + "bishop" + ".png"))
                                            .getImage()
                                            .getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
                                    buttons[finalRow][finalCol].setBackground(Color.GREEN);
                                    buttons[finalRow + (white ? 1 : -1)][finalCol].setBackground(Color.GREEN);
                                    buttons[finalRow + (white ? 2 : -2)][finalCol].setBackground(Color.GREEN);
                                    buttons[finalRow + (white ? 3 : -3)][finalCol].setBackground(Color.GREEN);
                                }
                                clickedSquare = null;
                                if (!promoting) {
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
                            }
                            if (playerMoved.get() && !promoting) {
                                board.computerMove(false, board.getLevel());
                                playerMoved.set(false);
                            }
                            if (ChessGame.fogOfWar) {
                                createFog(ChessBoard.getVisibleSquares(true));
                            }

                        }
                    } else {
                        if (finalRow == (promotingWhite ? 0 : 7) && finalCol == promotingCol) {
                            ChessBoard.promotePawn(ChessBoard.getSquare((promotingWhite ? 0 : 7), promotingCol),
                                    new Queen(ChessBoard.getSquare((promotingWhite ? 0 : 7), promotingCol),
                                            promotingWhite));
                            buttons[(promotingWhite ? 0 : 7)][promotingCol].setIcon(new ImageIcon((new ImageIcon(
                                    "src/images/pieces/" + (promotingWhite ? "white" : "black") + "queen" + ".png"))
                                    .getImage()
                                    .getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
                            Piece piece;
                            String type;
                            if (board.getSquareOccupied((promotingWhite ? 1 : 6), promotingCol)) {
                                piece = board.getSquare((promotingWhite ? 1 : 6), promotingCol).getPiece();
                                type = switch (piece.getType()) {
                                    case "Q" -> "queen";
                                    case "B" -> "bishop";
                                    case "K" -> "king";
                                    case "N" -> "knight";
                                    case "R" -> "rook";
                                    case "P" -> "pawn";
                                    default -> "missingno";
                                };
                                buttons[(promotingWhite ? 1 : 6)][promotingCol].setIcon(new ImageIcon((new ImageIcon(
                                        "src/images/pieces/" + (piece.isWhite ? "white" : "black") + type + ".png"))
                                        .getImage()
                                        .getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
                            } else {
                                buttons[(promotingWhite ? 1 : 6)][promotingCol].setIcon(null);
                            }
                            if (board.getSquareOccupied((promotingWhite ? 2 : 5), promotingCol)) {
                                piece = board.getSquare((promotingWhite ? 2 : 5), promotingCol).getPiece();
                                type = switch (piece.getType()) {
                                    case "Q" -> "queen";
                                    case "B" -> "bishop";
                                    case "K" -> "king";
                                    case "N" -> "knight";
                                    case "R" -> "rook";
                                    case "P" -> "pawn";
                                    default -> "missingno";
                                };
                                buttons[(promotingWhite ? 2 : 5)][promotingCol].setIcon(new ImageIcon((new ImageIcon(
                                        "src/images/pieces/" + (piece.isWhite ? "white" : "black") + type + ".png"))
                                        .getImage()
                                        .getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
                            } else {
                                buttons[(promotingWhite ? 2 : 5)][promotingCol].setIcon(null);
                            }
                            if (board.getSquareOccupied((promotingWhite ? 3 : 4), promotingCol)) {
                                piece = board.getSquare((promotingWhite ? 3 : 4), promotingCol).getPiece();
                                type = switch (piece.getType()) {
                                    case "Q" -> "queen";
                                    case "B" -> "bishop";
                                    case "K" -> "king";
                                    case "N" -> "knight";
                                    case "R" -> "rook";
                                    case "P" -> "pawn";
                                    default -> "missingno";
                                };
                                buttons[(promotingWhite ? 3 : 4)][promotingCol].setIcon(new ImageIcon((new ImageIcon(
                                        "src/images/pieces/" + (piece.isWhite ? "white" : "black") + type + ".png"))
                                        .getImage()
                                        .getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
                            } else {
                                buttons[(promotingWhite ? 3 : 4)][promotingCol].setIcon(null);
                            }
                            promoting = false;
                            playerMoved.set(true);
                            board.computerMove(false, board.getLevel());
                            for (int row2 = 0; row2 < 8; row2++) {
                                for (int col2 = 0; col2 < 8; col2++) {
                                    if ((row2 + col2) % 2 == 1) {
                                        buttons[row2][col2].setBackground(new Color(125, 148, 93));
                                    } else {
                                        buttons[row2][col2].setBackground(new Color(238, 238, 213));
                                    }
                                }
                            }
                        } else if (finalRow == (promotingWhite ? 1 : 6) && finalCol == promotingCol) {
                            ChessBoard.promotePawn(ChessBoard.getSquare((promotingWhite ? 0 : 7), promotingCol),
                                    new Knight(ChessBoard.getSquare((promotingWhite ? 0 : 7), promotingCol),
                                            promotingWhite));
                            buttons[(promotingWhite ? 0 : 7)][promotingCol].setIcon(new ImageIcon((new ImageIcon(
                                    "src/images/pieces/" + (promotingWhite ? "white" : "black") + "knight" + ".png"))
                                    .getImage()
                                    .getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
                            Piece piece;
                            String type;
                            if (board.getSquareOccupied((promotingWhite ? 1 : 6), promotingCol)) {
                                piece = board.getSquare((promotingWhite ? 1 : 6), promotingCol).getPiece();
                                type = switch (piece.getType()) {
                                    case "Q" -> "queen";
                                    case "B" -> "bishop";
                                    case "K" -> "king";
                                    case "N" -> "knight";
                                    case "R" -> "rook";
                                    case "P" -> "pawn";
                                    default -> "missingno";
                                };
                                buttons[(promotingWhite ? 1 : 6)][promotingCol].setIcon(new ImageIcon((new ImageIcon(
                                        "src/images/pieces/" + (piece.isWhite ? "white" : "black") + type + ".png"))
                                        .getImage()
                                        .getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
                            } else {
                                buttons[(promotingWhite ? 1 : 6)][promotingCol].setIcon(null);
                            }
                            if (board.getSquareOccupied((promotingWhite ? 2 : 5), promotingCol)) {
                                piece = board.getSquare((promotingWhite ? 2 : 5), promotingCol).getPiece();
                                type = switch (piece.getType()) {
                                    case "Q" -> "queen";
                                    case "B" -> "bishop";
                                    case "K" -> "king";
                                    case "N" -> "knight";
                                    case "R" -> "rook";
                                    case "P" -> "pawn";
                                    default -> "missingno";
                                };
                                buttons[(promotingWhite ? 2 : 5)][promotingCol].setIcon(new ImageIcon((new ImageIcon(
                                        "src/images/pieces/" + (piece.isWhite ? "white" : "black") + type + ".png"))
                                        .getImage()
                                        .getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
                            } else {
                                buttons[(promotingWhite ? 2 : 5)][promotingCol].setIcon(null);
                            }
                            if (board.getSquareOccupied((promotingWhite ? 3 : 4), promotingCol)) {
                                piece = board.getSquare((promotingWhite ? 3 : 4), promotingCol).getPiece();
                                type = switch (piece.getType()) {
                                    case "Q" -> "queen";
                                    case "B" -> "bishop";
                                    case "K" -> "king";
                                    case "N" -> "knight";
                                    case "R" -> "rook";
                                    case "P" -> "pawn";
                                    default -> "missingno";
                                };
                                buttons[(promotingWhite ? 3 : 4)][promotingCol].setIcon(new ImageIcon((new ImageIcon(
                                        "src/images/pieces/" + (piece.isWhite ? "white" : "black") + type + ".png"))
                                        .getImage()
                                        .getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
                            } else {
                                buttons[(promotingWhite ? 3 : 4)][promotingCol].setIcon(null);
                            }
                            promoting = false;
                            playerMoved.set(true);
                            board.computerMove(false, board.getLevel());
                            for (int row2 = 0; row2 < 8; row2++) {
                                for (int col2 = 0; col2 < 8; col2++) {
                                    if ((row2 + col2) % 2 == 1) {
                                        buttons[row2][col2].setBackground(new Color(125, 148, 93));
                                    } else {
                                        buttons[row2][col2].setBackground(new Color(238, 238, 213));
                                    }
                                }
                            }

                        } else if (finalRow == (promotingWhite ? 2 : 5) && finalCol == promotingCol) {
                            ChessBoard.promotePawn(ChessBoard.getSquare((promotingWhite ? 0 : 7), promotingCol),
                                    new Rook(ChessBoard.getSquare((promotingWhite ? 0 : 7), promotingCol),
                                            promotingWhite));
                            buttons[(promotingWhite ? 0 : 7)][promotingCol].setIcon(new ImageIcon((new ImageIcon(
                                    "src/images/pieces/" + (promotingWhite ? "white" : "black") + "rook" + ".png"))
                                    .getImage()
                                    .getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
                            Piece piece;
                            String type;
                            if (board.getSquareOccupied((promotingWhite ? 1 : 6), promotingCol)) {
                                piece = board.getSquare((promotingWhite ? 1 : 6), promotingCol).getPiece();
                                type = switch (piece.getType()) {
                                    case "Q" -> "queen";
                                    case "B" -> "bishop";
                                    case "K" -> "king";
                                    case "N" -> "knight";
                                    case "R" -> "rook";
                                    case "P" -> "pawn";
                                    default -> "missingno";
                                };
                                buttons[(promotingWhite ? 1 : 6)][promotingCol].setIcon(new ImageIcon((new ImageIcon(
                                        "src/images/pieces/" + (piece.isWhite ? "white" : "black") + type + ".png"))
                                        .getImage()
                                        .getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
                            } else {
                                buttons[(promotingWhite ? 1 : 6)][promotingCol].setIcon(null);
                            }
                            if (board.getSquareOccupied((promotingWhite ? 2 : 5), promotingCol)) {
                                piece = board.getSquare((promotingWhite ? 2 : 5), promotingCol).getPiece();
                                type = switch (piece.getType()) {
                                    case "Q" -> "queen";
                                    case "B" -> "bishop";
                                    case "K" -> "king";
                                    case "N" -> "knight";
                                    case "R" -> "rook";
                                    case "P" -> "pawn";
                                    default -> "missingno";
                                };
                                buttons[(promotingWhite ? 2 : 5)][promotingCol].setIcon(new ImageIcon((new ImageIcon(
                                        "src/images/pieces/" + (piece.isWhite ? "white" : "black") + type + ".png"))
                                        .getImage()
                                        .getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
                            } else {
                                buttons[(promotingWhite ? 2 : 5)][promotingCol].setIcon(null);
                            }
                            if (board.getSquareOccupied((promotingWhite ? 3 : 4), promotingCol)) {
                                piece = board.getSquare((promotingWhite ? 3 : 4), promotingCol).getPiece();
                                type = switch (piece.getType()) {
                                    case "Q" -> "queen";
                                    case "B" -> "bishop";
                                    case "K" -> "king";
                                    case "N" -> "knight";
                                    case "R" -> "rook";
                                    case "P" -> "pawn";
                                    default -> "missingno";
                                };
                                buttons[(promotingWhite ? 3 : 4)][promotingCol].setIcon(new ImageIcon((new ImageIcon(
                                        "src/images/pieces/" + (piece.isWhite ? "white" : "black") + type + ".png"))
                                        .getImage()
                                        .getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
                            } else {
                                buttons[(promotingWhite ? 3 : 4)][promotingCol].setIcon(null);
                            }
                            promoting = false;
                            playerMoved.set(true);
                            board.computerMove(false, board.getLevel());
                            for (int row2 = 0; row2 < 8; row2++) {
                                for (int col2 = 0; col2 < 8; col2++) {
                                    if ((row2 + col2) % 2 == 1) {
                                        buttons[row2][col2].setBackground(new Color(125, 148, 93));
                                    } else {
                                        buttons[row2][col2].setBackground(new Color(238, 238, 213));
                                    }
                                }
                            }
                        } else if (finalRow == (promotingWhite ? 3 : 4) && finalCol == promotingCol) {
                            ChessBoard.promotePawn(ChessBoard.getSquare((promotingWhite ? 0 : 7), promotingCol),
                                    new Bishop(ChessBoard.getSquare((promotingWhite ? 0 : 7), promotingCol),
                                            promotingWhite));
                            buttons[(promotingWhite ? 0 : 7)][promotingCol].setIcon(new ImageIcon((new ImageIcon(
                                    "src/images/pieces/" + (promotingWhite ? "white" : "black") + "bishop" + ".png"))
                                    .getImage()
                                    .getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
                            Piece piece;
                            String type;
                            if (board.getSquareOccupied((promotingWhite ? 1 : 6), promotingCol)) {
                                piece = board.getSquare((promotingWhite ? 1 : 6), promotingCol).getPiece();
                                type = switch (piece.getType()) {
                                    case "Q" -> "queen";
                                    case "B" -> "bishop";
                                    case "K" -> "king";
                                    case "N" -> "knight";
                                    case "R" -> "rook";
                                    case "P" -> "pawn";
                                    default -> "missingno";
                                };
                                buttons[(promotingWhite ? 1 : 6)][promotingCol].setIcon(new ImageIcon((new ImageIcon(
                                        "src/images/pieces/" + (piece.isWhite ? "white" : "black") + type + ".png"))
                                        .getImage()
                                        .getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
                            } else {
                                buttons[(promotingWhite ? 1 : 6)][promotingCol].setIcon(null);
                            }
                            if (board.getSquareOccupied((promotingWhite ? 2 : 5), promotingCol)) {
                                piece = board.getSquare((promotingWhite ? 2 : 5), promotingCol).getPiece();
                                type = switch (piece.getType()) {
                                    case "Q" -> "queen";
                                    case "B" -> "bishop";
                                    case "K" -> "king";
                                    case "N" -> "knight";
                                    case "R" -> "rook";
                                    case "P" -> "pawn";
                                    default -> "missingno";
                                };
                                buttons[(promotingWhite ? 2 : 5)][promotingCol].setIcon(new ImageIcon((new ImageIcon(
                                        "src/images/pieces/" + (piece.isWhite ? "white" : "black") + type + ".png"))
                                        .getImage()
                                        .getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
                            } else {
                                buttons[(promotingWhite ? 2 : 5)][promotingCol].setIcon(null);
                            }
                            if (board.getSquareOccupied((promotingWhite ? 3 : 4), promotingCol)) {
                                piece = board.getSquare((promotingWhite ? 3 : 4), promotingCol).getPiece();
                                type = switch (piece.getType()) {
                                    case "Q" -> "queen";
                                    case "B" -> "bishop";
                                    case "K" -> "king";
                                    case "N" -> "knight";
                                    case "R" -> "rook";
                                    case "P" -> "pawn";
                                    default -> "missingno";
                                };
                                buttons[(promotingWhite ? 3 : 4)][promotingCol].setIcon(new ImageIcon((new ImageIcon(
                                        "src/images/pieces/" + (piece.isWhite ? "white" : "black") + type + ".png"))
                                        .getImage()
                                        .getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
                            } else {
                                buttons[(promotingWhite ? 3 : 4)][promotingCol].setIcon(null);
                            }
                            promoting = false;
                            playerMoved.set(true);
                            board.computerMove(false, board.getLevel());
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
                    }
                });
                buttons[row][col] = square;
                chessPanel.add(square);
            }
        }

        JPanel historyControls = new JPanel();
        JButton undoButton = new JButton("Undo turn");
        undoButton.addActionListener(e -> {
            if (!promoting && ChessBoard.undoTurn()) {
                refreshBoard();
                refreshMoveHistory();
            }
        });
        JButton redoButton = new JButton("Redo turn");
        redoButton.addActionListener(e -> {
            if (!promoting && ChessBoard.redoTurn()) {
                refreshBoard();
                refreshMoveHistory();
            }
        });
        historyControls.add(undoButton);
        historyControls.add(redoButton);

        JScrollPane historyScrollPane = new JScrollPane(moveHistoryTree);
        historyScrollPane.setPreferredSize(new Dimension(240, 0));
        add(chessPanel, BorderLayout.CENTER);
        add(historyControls, BorderLayout.SOUTH);
        add(historyScrollPane, BorderLayout.EAST);

        setVisible(true);
        if (ChessGame.fogOfWar) {
            createFog(ChessBoard.getVisibleSquares(true));
        }
    }

    public JButton getButton(int x, int y) {
        return buttons[x][y];
    }

    private void refreshBoard() {
        clickedSquare = null;
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                JButton button = buttons[row][col];
                Square square = ChessBoard.getSquare(row, col);
                button.setIcon(null);
                button.setBackground((row + col) % 2 == 1
                        ? new Color(125, 148, 93)
                        : new Color(238, 238, 213));
                button.setEnabled(true);
                if (square.getOccupied()) {
                    Piece piece = square.getPiece();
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
                    ImageIcon icon = new ImageIcon("src/images/pieces/" + color + type + ".png");
                    button.setIcon(new ImageIcon(icon.getImage()
                            .getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
                }
            }
        }
        if (ChessGame.fogOfWar) {
            createFog(ChessBoard.getVisibleSquares(true));
        }
    }

    public void refreshMoveHistory() {
        moveHistoryTree.setModel(new javax.swing.tree.DefaultTreeModel(ChessBoard.getMoveHistoryTree()));
        for (int row = 0; row < moveHistoryTree.getRowCount(); row++) {
            moveHistoryTree.expandRow(row);
        }
    }

    public void gameEnd(boolean WinOrDraw, boolean whiteWin) {
        System.out.println("Playing we!");
        if (WinOrDraw) {
            if (whiteWin) {
                playSound("src/sfx/win.wav");
                JOptionPane.showMessageDialog(this, "You Win!");
            } else {
                playSound("src/sfx/lose.wav");
                JOptionPane.showMessageDialog(this, "You Lose...");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Draw :|");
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