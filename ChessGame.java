
import javax.swing.*;

public class ChessGame {
    private static ChessGUI cGUI;
    public static UCIEngine engine = new UCIEngine();
    private static ChessBoard board;
    public static boolean chess960 = false;
    public static boolean fogOfWar = false;
    public static boolean superPieces = false;

    public static void main(String[] args) {

        try {
            engine.start("src/engines/stockfish.exe");
        } catch (Exception e) {
            e.printStackTrace();
        }

        returnToTitle();
    }

    public static void startGame(int level, boolean g1, boolean g2, boolean g3) {
        chess960 = g1;
        fogOfWar = g2;
        superPieces = g3;

        board = new ChessBoard();
        board.populateBoard();
        board.setLevel(level);

        System.err.println(chess960);

        System.err.println(chess960);

        System.err.println("e");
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
