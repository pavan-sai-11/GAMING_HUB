package project1;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class MainMenuPanel extends JPanel {

    private ParticleSystem particleSystem;
    private Timer timer;

    public MainMenuPanel(TicTacToeGUI parent) {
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

        // Title with Glow
        GlowingLabel titleLabel = new GlowingLabel("GAME HUB");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 60)); // Larger, bolder font
        gbc.gridy = 0;
        add(titleLabel, gbc);

        // Buttons
        gbc.gridy++;
        add(createModernButton("Play Tic Tac Toe", e -> parent.showGameModeSelection(), new Color(100, 200, 255)), gbc);

        gbc.gridy++;
        add(createModernButton("Play Snake", e -> parent.showSnakeGame(), new Color(100, 255, 100)), gbc);

        gbc.gridy++;
        add(createModernButton("Play Pong", e -> parent.showPongGame(), new Color(255, 100, 255)), gbc);

        gbc.gridy++;
        add(createModernButton("Play Flappy Bird", e -> parent.showFlappyBirdGame(), new Color(255, 200, 100)), gbc);

        gbc.gridy++;
        add(createModernButton("Play Breakout", e -> parent.showBreakoutGame(), new Color(255, 50, 50)), gbc); // Red/Orange
                                                                                                               // Neon

        gbc.gridy++;
        add(createModernButton("Play 2048", e -> parent.showTwoZeroFourEightGame(), new Color(200, 200, 50)), gbc); // Yellow/Gold
                                                                                                                    // Neon

        gbc.gridy++;
        add(createModernButton("Exit", e -> System.exit(0), new Color(255, 100, 100)), gbc);
    }

    private ModernButton createModernButton(String text, java.awt.event.ActionListener action, Color baseColor) {
        ModernButton button = new ModernButton(text, baseColor);
        button.setPreferredSize(new Dimension(300, 60)); // Larger buttons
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

        // --- NEBULA BACKGROUND ---

        // 1. Deep Void Base
        g2d.setColor(new Color(5, 5, 15)); // Almost black, slight blue tint
        g2d.fillRect(0, 0, w, h);

        // 2. Cosmic Clouds (Radial Gradients)
        // Top-Left: Cyan/Blue Glow
        RadialGradientPaint nebula1 = new RadialGradientPaint(
                new Point(0, 0),
                w * 0.8f,
                new float[] { 0.0f, 1.0f },
                new Color[] { new Color(0, 100, 200, 50), new Color(0, 0, 0, 0) });
        g2d.setPaint(nebula1);
        g2d.fillRect(0, 0, w, h);

        // Bottom-Right: Magenta/Purple Glow
        RadialGradientPaint nebula2 = new RadialGradientPaint(
                new Point(w, h),
                w * 0.8f,
                new float[] { 0.0f, 1.0f },
                new Color[] { new Color(200, 0, 100, 50), new Color(0, 0, 0, 0) });
        g2d.setPaint(nebula2);
        g2d.fillRect(0, 0, w, h);

        // Center: Deep Purple/Void
        RadialGradientPaint nebula3 = new RadialGradientPaint(
                new Point(w / 2, h / 2),
                w * 0.6f,
                new float[] { 0.0f, 1.0f },
                new Color[] { new Color(80, 0, 120, 30), new Color(0, 0, 0, 0) });
        g2d.setPaint(nebula3);
        g2d.fillRect(0, 0, w, h);

        // 3. Stars / Particles
        if (particleSystem != null) {
            particleSystem.draw(g2d);
        }

        // 4. Vignette (Darken corners for focus)
        RadialGradientPaint vignette = new RadialGradientPaint(
                new Point(w / 2, h / 2),
                w,
                new float[] { 0.5f, 1.0f }, // Start fading halfway out
                new Color[] { new Color(0, 0, 0, 0), new Color(0, 0, 0, 200) } // Darker edges
        );
        g2d.setPaint(vignette);
        g2d.fillRect(0, 0, w, h);
    }

    // Inner class for Glowing Text
    private static class GlowingLabel extends JLabel {
        public GlowingLabel(String text) {
            super(text, SwingConstants.CENTER);
            setForeground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            String text = getText();
            FontMetrics fm = g2d.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(text)) / 2;
            int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();

            // 1. Outer Glow (Multiple layers for softness)
            g2d.setColor(new Color(0, 255, 255, 50)); // Cyan glow
            for (int i = 0; i < 4; i++) {
                g2d.drawString(text, x - i, y - i);
                g2d.drawString(text, x + i, y + i);
                g2d.drawString(text, x - i, y + i);
                g2d.drawString(text, x + i, y - i);
            }

            // 2. Main Text Gradient
            GradientPaint textPaint = new GradientPaint(x, y - fm.getAscent(), new Color(224, 255, 255), x, y,
                    new Color(0, 200, 255));
            g2d.setPaint(textPaint);
            g2d.drawString(text, x, y);

            // 3. White Outline (Subtle)
            g2d.setColor(new Color(255, 255, 255, 100));
            g2d.drawString(text, x, y);
        }
    }
}