import javax.swing.*;

public class ChessGame {
    private static ChessGUI cGUI;

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            ChessBoard board = new ChessBoard();
            board.populateBoard();

            // System.out.println(board.getSquare(0, 0).getPiece());
            ChessGUI gui = new ChessGUI(board);
            gui.setResizable(false);
            gui.setVisible(true);
            cGUI = gui;
            board.attemptMove(new MovePair(ChessBoard.getSquare(7, 0), ChessBoard.getSquare(5, 0)));

        });
    }
    public static ChessGUI getGUI() {
        return cGUI;
    }
}