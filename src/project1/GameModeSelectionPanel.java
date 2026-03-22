package project1;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class GameModeSelectionPanel extends JPanel {

    private ParticleSystem particleSystem;
    private Timer timer;

    public GameModeSelectionPanel(TicTacToeGUI parent) {
        setLayout(new GridBagLayout());
        setPreferredSize(new Dimension(800, 600));

        particleSystem = new ParticleSystem(800, 600);
        timer = new Timer(16, e -> {
            particleSystem.update();
            repaint();
        });
        timer.start();

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        // Title
        JLabel titleLabel = new JLabel("SELECT MODE", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
        titleLabel.setForeground(Color.WHITE);
        // Shadow effect
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        gbc.gridy = 0;
        add(titleLabel, gbc);

        // Buttons
        gbc.gridy++;
        add(createModernButton("Single Player (vs AI)", e -> parent.showDifficultySelection(),
                new Color(100, 200, 255)), gbc);

        gbc.gridy++;
        add(createModernButton("Two Players", e -> {
            parent.setSinglePlayerMode(false); // Set to 2P mode
            parent.showTicTacToeGame();
        }, new Color(255, 200, 100)), gbc);

        gbc.gridy++;
        add(createModernButton("⬅ Back", e -> parent.showMainMenu(), new Color(255, 100, 100)), gbc);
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
        // Modern Gradient
        Color color1 = new Color(15, 32, 39);
        Color color2 = new Color(32, 58, 67);
        Color color3 = new Color(44, 83, 100);
        GradientPaint gp = new GradientPaint(0, 0, color1, w, h, color3);
        g2d.setPaint(gp);
        g2d.fillRect(0, 0, w, h);

        if (particleSystem != null) {
            particleSystem.draw(g2d);
        }
    }
}
