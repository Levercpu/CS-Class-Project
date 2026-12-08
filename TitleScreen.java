
import java.awt.*;
import javax.swing.*;

public class TitleScreen extends JFrame {

    public TitleScreen() {
        setTitle("Chess");
        setSize(600, 500);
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

        JButton noob = new JButton("NOOB");
        noob.setFont(new Font("Arial", Font.BOLD, 24));
        noob.setAlignmentX(Component.CENTER_ALIGNMENT);
        noob.setFocusPainted(false);

        noob.addActionListener(e -> {
            dispose();
            ChessGame.startGame(0);
        });

        JButton easy = new JButton("EASY");
        easy.setFont(new Font("Arial", Font.BOLD, 24));
        easy.setAlignmentX(Component.CENTER_ALIGNMENT);
        easy.setFocusPainted(false);

        easy.addActionListener(e -> {
            dispose();
            ChessGame.startGame(1);
        });

        JButton impossible = new JButton("IMPOSSIBLE");
        impossible.setFont(new Font("Arial", Font.BOLD, 24));
        impossible.setAlignmentX(Component.CENTER_ALIGNMENT);
        impossible.setFocusPainted(false);

        impossible.addActionListener(e -> {
            dispose();
            ChessGame.startGame(4);
        });

        panel.add(Box.createVerticalGlue());
        panel.add(title);
        panel.add(Box.createRigidArea(new Dimension(0, 50)));
        panel.add(noob);
        panel.add(easy);
        panel.add(impossible);
        panel.add(Box.createVerticalGlue());

        add(panel);
    }
}
