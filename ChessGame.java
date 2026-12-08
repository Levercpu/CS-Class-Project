
import javax.swing.*;

public class ChessGame {
    private static ChessGUI cGUI;
    public static UCIEngine engine = new UCIEngine();
    private static ChessBoard board;

    public static void main(String[] args) {

        try {
            engine.start("src/engines/stockfish.exe");
        } catch (Exception e) {
            e.printStackTrace();
        }

        returnToTitle();
    }

    public static void startGame(int level) {

        board = new ChessBoard();
        board.populateBoard();
        board.setLevel(level);

        cGUI = new ChessGUI(board);
        cGUI.setResizable(false);
        cGUI.setVisible(true);
    }

    public static void returnToTitle() {
        SwingUtilities.invokeLater(() -> {

            if (cGUI != null) {
                cGUI.setVisible(false);
                cGUI.dispose();
                cGUI = null;
            }

            TitleScreen titleScreen = new TitleScreen();
            titleScreen.setVisible(true);
        });
    }

    public static ChessGUI getGUI() {
        return cGUI;
    }
}
