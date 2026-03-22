package project1;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class DifficultySelectionPanel extends JPanel {

    private ParticleSystem particleSystem;
    private Timer timer;

    public DifficultySelectionPanel(TicTacToeGUI parent) {
        setLayout(new GridBagLayout());
        setPreferredSize(new Dimension(800, 600));

        particleSystem = new ParticleSystem(800, 600);
        timer = new Timer(16, e -> {
            particleSystem.update();
            repaint();
        });
        timer.start();

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        // Title
        JLabel titleLabel = new JLabel("SELECT DIFFICULTY", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        titleLabel.setForeground(Color.WHITE);
        gbc.gridy = 0;
        add(titleLabel, gbc);

        // Buttons
        gbc.gridy++;
        add(createModernButton("Easy", e -> {
            parent.setSinglePlayerMode(true);
            parent.setDifficulty(GamePanel.Difficulty.EASY);
            parent.showTicTacToeGame();
        }, new Color(100, 255, 100)), gbc);

        gbc.gridy++;
        add(createModernButton("Medium", e -> {
            parent.setSinglePlayerMode(true);
            parent.setDifficulty(GamePanel.Difficulty.MEDIUM);
            parent.showTicTacToeGame();
        }, new Color(255, 200, 100)), gbc);

        gbc.gridy++;
        add(createModernButton("Hard", e -> {
            parent.setSinglePlayerMode(true);
            parent.setDifficulty(GamePanel.Difficulty.HARD);
            parent.showTicTacToeGame();
        }, new Color(255, 100, 100)), gbc);

        gbc.gridy++;
        add(createModernButton("⬅ Back", e -> parent.showGameModeSelection(), new Color(100, 200, 255)), gbc);
    }

    private ModernButton createModernButton(String text, java.awt.event.ActionListener action, Color baseColor) {
        ModernButton button = new ModernButton(text, baseColor);
        button.setPreferredSize(new Dimension(300, 60));
        button.addActionListener(action);
        return button;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        int w = getWidth();
        int h = getHeight();
        Color color1 = new Color(43, 88, 118);
        Color color2 = new Color(78, 67, 118);
        GradientPaint gp = new GradientPaint(0, 0, color1, 0, h, color2);
        g2d.setPaint(gp);
        g2d.fillRect(0, 0, w, h);

        if (particleSystem != null) {
            particleSystem.draw(g2d);
        }
    }
}
