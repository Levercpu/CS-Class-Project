
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;

/**
 * Displays the game title screen and difficulty and game-mode controls.
 */
public class TitleScreen extends JFrame {

    private boolean chess960 = false;
    private boolean fogOfWar = false;
    private boolean superPieces = false;

    /**
      * setup for the title screen of the application. Allows for gamemode and bot difficulty selection for the game.
     */
    public TitleScreen() {
        setTitle("Chess");
        setSize(600, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(40, 40, 40));

        JLabel title = new JLabel("CHESS 2103");
        title.setFont(new Font("Arial", Font.BOLD, 64));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JToggleButton chess960Toggle = new JToggleButton("CHESS960");
        chess960Toggle.setFont(new Font("Arial", Font.BOLD, 18));
        chess960Toggle.setAlignmentX(Component.CENTER_ALIGNMENT);
        chess960Toggle.setFocusPainted(false);

        chess960Toggle.addActionListener(e -> {
            chess960 = chess960Toggle.isSelected();
            System.err.println(chess960);
        });

        JToggleButton fogToggle = new JToggleButton("FOG OF WAR");
        fogToggle.setFont(new Font("Arial", Font.BOLD, 18));
        fogToggle.setAlignmentX(Component.CENTER_ALIGNMENT);
        fogToggle.setFocusPainted(false);

        fogToggle.addActionListener(e -> fogOfWar = fogToggle.isSelected());

        JToggleButton superPiecesToggle = new JToggleButton("SUPERPIECES");
        superPiecesToggle.setFont(new Font("Arial", Font.BOLD, 18));
        superPiecesToggle.setAlignmentX(Component.CENTER_ALIGNMENT);
        superPiecesToggle.setFocusPainted(false);

        superPiecesToggle.addActionListener(e -> superPieces = superPiecesToggle.isSelected());

        JButton noob = new JButton("NOOB");
        noob.setFont(new Font("Arial", Font.BOLD, 24));
        noob.setAlignmentX(Component.CENTER_ALIGNMENT);
        noob.setFocusPainted(false);

        noob.addActionListener(e -> {
            dispose();
            ChessGame.startGame(0, chess960, fogOfWar, superPieces);
        });

        JButton easy = new JButton("EASY");
        easy.setFont(new Font("Arial", Font.BOLD, 24));
        easy.setAlignmentX(Component.CENTER_ALIGNMENT);
        easy.setFocusPainted(false);

        easy.addActionListener(e -> {
            dispose();
            ChessGame.startGame(1, chess960, fogOfWar, superPieces);
        });

        JButton medium = new JButton("MEDIUM (1200)");
        medium.setFont(new Font("Arial", Font.BOLD, 24));
        medium.setAlignmentX(Component.CENTER_ALIGNMENT);
        medium.setFocusPainted(false);

        medium.addActionListener(e -> {
            dispose();
            ChessGame.startGame(2, chess960, fogOfWar, superPieces);
        });

        JButton hard = new JButton("HARD (2000)");
        hard.setFont(new Font("Arial", Font.BOLD, 24));
        hard.setAlignmentX(Component.CENTER_ALIGNMENT);
        hard.setFocusPainted(false);

        hard.addActionListener(e -> {
            dispose();
            ChessGame.startGame(3, chess960, fogOfWar, superPieces);
        });

        JButton impossible = new JButton("IMPOSSIBLE (3100)");
        impossible.setFont(new Font("Arial", Font.BOLD, 24));
        impossible.setAlignmentX(Component.CENTER_ALIGNMENT);
        impossible.setFocusPainted(false);

        impossible.addActionListener(e -> {
            dispose();
            ChessGame.startGame(4, chess960, fogOfWar, superPieces);
        });

        panel.add(Box.createVerticalGlue());
        panel.add(title);
        panel.add(Box.createRigidArea(new Dimension(0, 30)));

        panel.add(chess960Toggle);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(fogToggle);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        // panel.add(superPiecesToggle);

        panel.add(Box.createRigidArea(new Dimension(0, 25)));

        panel.add(noob);
        panel.add(easy);
        panel.add(medium);
        panel.add(hard);
        panel.add(impossible);

        panel.add(Box.createVerticalGlue());

        add(panel);
    }
}
