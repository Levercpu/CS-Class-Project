
import javax.swing.*;

/**
 * Entry point and shared application state for the chess game.
 */
public class ChessGame {
    private static ChessGUI cGUI;
    public static UCIEngine engine = new UCIEngine();
    private static ChessBoard board;
    public static boolean chess960 = false;
    public static boolean fogOfWar = false;
    public static boolean superPieces = false;

    /**
     * Starts the chess application and opens the title screen.
     *
     * @param args command-line arguments passed to the application
     */
    public static void main(String[] args) {

        try {
            engine.start("src/engines/stockfish.exe");
        } catch (Exception e) {
            e.printStackTrace();
        }

        returnToTitle();
    }

    /**
     * Starts the game against the computer at the level you choose to play at. Also allows for you to select the gamemode.
     * @param level The level the chess computer is at
     * @param g1 if you are doing gamemode 1
     * @param g2 if you are doing gamemode 2
     * @param g3 if you are doing gamemode 3
     */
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

    /**
     * Returns the user to the title due to the game ending. Removes the board gui and adds the title screen ui. (allowing to start a new game)
     */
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

    /**
     * Gets the currently displayed chess game window.
     *
     * @return the active GUI, or {@code null} if no game window is open
     */
    public static ChessGUI getGUI() {
        return cGUI;
    }
}
