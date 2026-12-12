import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.swing.*;

/**
 * Provides the graphical interface for displaying and interacting with a chess game.
 */
public class ChessGUI extends JFrame {

    private static JButton[][] buttons = new JButton[8][8];
    private static Square clickedSquare = null;
    private static final Icon BLANK = new ImageIcon(new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB));
    private boolean promoting = false;
    private int promotingCol;
    private boolean promotingWhite;
    private final JTree moveHistoryTree = new JTree(ChessBoard.getMoveHistoryTree());

    /**
     * Creates the main chess game window and initializes its controls.
     *
     * @param board the chessboard to display
     */
    public ChessGUI(ChessBoard board) {

        setTitle("Chess CS2103");
        setSize(1250, 1000);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel chessPanel = new JPanel(new GridLayout(8, 8));

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {

                JButton square = new JButton();

                square.setFont(new Font("SansSerif", Font.PLAIN, 39));

                int finalRow = row;
                int finalCol = col;
                /*
                Adds action listers to the buttons using lambda expression.
                 */
                square.addActionListener(e -> {
                    if (ChessBoard.isGameEnded()) {
                        return;
                    }
                    /*
                    Normal path if not promoting
                     */
                    if (!promoting) {
                        // if you havent clicked a square yet, your clicked square will be set to the square you just click, and the moves you can make
                        // will be highlighted in blue, and the captures you can make will be highlighted in red.
                        if (clickedSquare == null) {
                            Square boardSquare = ChessBoard.getSquare(finalRow, finalCol);
                            if (boardSquare.getOccupied() && boardSquare.getPiece().isWhite) {
                                clickedSquare = boardSquare;
                                playSound("src/sfx/generic.wav");
                                for (MovePair m : clickedSquare.getPiece().getValidCaptures().keySet()) {
                                    buttons[m.to.row][m.to.col].setBackground(Color.RED);
                                }
                                for (MovePair m : clickedSquare.getPiece().getValidMoves().keySet()) {
                                    buttons[m.to.row][m.to.col].setBackground(new Color(0, 0, 125));
                                }
                            }
                        } else {
                            // If a clicked square was already set(this is your second move, the button will attempt to make an actual move)
                            // it updates the movest, and attempts the move of the array (converted from arraylist) referenced by the movepair (from,to) or 1st to 2nd square
                            ChessBoard.updateMoveSet();
                            boolean white = clickedSquare.getPiece().isWhite;
                            boolean moved = ChessBoard.attemptMove(
                                    ChessBoard.getMoves(new MovePair(clickedSquare, ChessBoard.getSquare(finalRow, finalCol)))
                                            .toArray(MovePair[]::new));
                            clickedSquare = null;
                            // this is to check if you just pushed a pawn to the row where it would be promoted.
                            // if this happens it sets the icons of the 4 pieces in the same column to the 4 pieces it can promote to, and highlights them green.
                            if (moved && ((white && finalRow == 0) || (!white && finalRow == 7))
                                    && ChessBoard.getSquare(finalRow, finalCol).getPiece() instanceof Pawn) {
                                promoting = true;
                                promotingCol = finalCol;
                                promotingWhite = white;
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
                                return;
                            }

                            refreshBoard();
                            if (moved && !ChessBoard.isGameEnded()) {
                                board.computerMove(false, board.getLevel());
                                if (ChessGame.fogOfWar) {
                                    createFog(ChessBoard.getVisibleSquares(true));
                                }
                            }
                        }
                        // executed if you are promoting, realizes what piece you selected based on the square you clicked,
                        // and promotes the pawn to this piece
                    } else {
                        boolean correct = false;
                        Square promoSquare = ChessBoard.getSquare(promotingWhite ? 0 : 7, promotingCol);
                        if (finalRow == (promotingWhite ? 0 : 7) && finalCol == promotingCol) {
                            ChessBoard.promotePawn(promoSquare, new Queen(null, promotingWhite));
                            correct = true;
                        } else if (finalRow == (promotingWhite ? 1 : 6) && finalCol == promotingCol) {
                            ChessBoard.promotePawn(promoSquare, new Knight(null, promotingWhite));
                            correct = true;
                        } else if (finalRow == (promotingWhite ? 2 : 5) && finalCol == promotingCol) {
                            ChessBoard.promotePawn(promoSquare, new Rook(null, promotingWhite));
                            correct = true;
                        } else if (finalRow == (promotingWhite ? 3 : 4) && finalCol == promotingCol) {
                            ChessBoard.promotePawn(promoSquare, new Bishop(null, promotingWhite));
                            correct = true;
                        }
                        // if you ended up actually selecting a piece to promote to, it lets the computer play and refreshes the board
                        if (correct) {
                            promoting = false;
                            refreshBoard();
                            if (!ChessBoard.isGameEnded()) {
                                board.computerMove(false, board.getLevel());
                                if (ChessGame.fogOfWar) {
                                    createFog(ChessBoard.getVisibleSquares(true));
                                }
                            }
                        }
                    }
                });
                buttons[row][col] = square;
                chessPanel.add(square);
            }
        }
        setPiecesIconsToReality(board);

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

    /**
     * Updates all the squares to reset them to black and white coloring (removing blue,green,red) and so the piece icons match the actual board
     * (to get rid of promotion artifacts)
     * @param board the current ChessBoard setup from which icons are generated.
     */
    public void setPiecesIconsToReality(ChessBoard board) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                if ((row + col) % 2 == 1) {
                    buttons[row][col].setBackground(new Color(125, 148, 93));
                } else {
                    buttons[row][col].setBackground(new Color(238, 238, 213));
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
                    buttons[row][col].setIcon(new ImageIcon(icon.getImage()
                            .getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
                } else {
                    buttons[row][col].setIcon(null);
                }
            }
        }
    }

    /**
     * Gets a board button at the specified row and column.
     *
     * @param x the row index
     * @param y the column index
     * @return the button for the requested square
     */
    public JButton getButton(int x, int y) {
        return buttons[x][y];
    }

    /**
     * Refreshes the board, sets the square to null, and updates pieces and background. Might be redundant.
     */
    public void refreshBoard() {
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

    /**
     * Refreshes the history of moves after (called after a moe is made to append it)
     */
    public void refreshMoveHistory() {
        moveHistoryTree.setModel(new javax.swing.tree.DefaultTreeModel(ChessBoard.getMoveHistoryTree()));
        for (int row = 0; row < moveHistoryTree.getRowCount(); row++) {
            moveHistoryTree.expandRow(row);
        }
    }

    /**
     * Visual effect triggered once game ended. Plays a sound, shows a popup and returns to title screen
     * @param WinOrDraw whether the game was ended in a win (true) or a draw (false)
     * @param whiteWin if white won (only used if not a draw, otherwise you can set any value as placeholder)
     */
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

    /**
     * Plays a sound from a filepath
     * @param filePath
     */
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

    /**
     * Creates visual fog by obscuring squares you are unable to see to set up for the fog of war gamemode
     * @param squares an array of booleans for what squares are visible or not.
     */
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