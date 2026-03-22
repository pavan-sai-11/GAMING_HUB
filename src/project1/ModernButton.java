package project1;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class ModernButton extends JButton {

    private Color baseColor;
    private boolean isHovered = false;
    private boolean isPressed = false;

    public ModernButton(String text) {
        this(text, new Color(50, 50, 50)); // Default dark gray
    }

    public ModernButton(String text, Color baseColor) {
        super(text);
        this.baseColor = baseColor;
        setFont(new Font("Segoe UI", Font.BOLD, 20)); // Verified modern font
        setForeground(Color.WHITE);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setBorderPainted(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                repaint();
                SoundManager.playSound("click");
            }

            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                isPressed = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                isPressed = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                isPressed = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Animation: Scale slightly on hover
        if (isHovered && !isPressed) {
            g2d.translate(w * 0.025, h * 0.025);
            g2d.scale(0.95, 0.95);
        }

        // --- NEON GLASS STYLE ---

        // 1. Background (Dark Glass)
        // Uniform dark background for all buttons to look sleek
        Color glassColor = new Color(10, 10, 10, 200);
        if (isPressed) {
            glassColor = new Color(30, 30, 30, 220);
        } else if (isHovered) {
            glassColor = new Color(20, 20, 20, 210);
        }

        g2d.setColor(glassColor);
        g2d.fillRoundRect(0, 0, w, h, 20, 20);

        // 2. Neon Border & Glow
        // The baseColor is now used for the Border and Glow, not the fill
        Color neonColor = baseColor;

        if (isHovered || isPressed) {
            // Strong Outer Glow on Hover using Stroke
            g2d.setColor(new Color(neonColor.getRed(), neonColor.getGreen(), neonColor.getBlue(), 100));
            g2d.setStroke(new BasicStroke(4f));
            g2d.drawRoundRect(2, 2, w - 4, h - 4, 20, 20);

            // Bright thinner border
            g2d.setColor(neonColor);
            g2d.setStroke(new BasicStroke(2f));
            g2d.drawRoundRect(2, 2, w - 4, h - 4, 20, 20);
        } else {
            // Dim border normally
            g2d.setColor(new Color(neonColor.getRed(), neonColor.getGreen(), neonColor.getBlue(), 100)); // Dim/Transparent
            g2d.setStroke(new BasicStroke(1.5f));
            g2d.drawRoundRect(1, 1, w - 2, h - 2, 20, 20);
        }

        // 3. Glass Reflection (Top Half)
        GradientPaint gloss = new GradientPaint(0, 0, new Color(255, 255, 255, 30), 0, h / 2,
                new Color(255, 255, 255, 0));
        g2d.setPaint(gloss);
        g2d.fillRoundRect(2, 2, w - 4, h / 2, 20, 20);

        // 4. Text
        FontMetrics fm = g2d.getFontMetrics();
        Rectangle stringBounds = fm.getStringBounds(getText(), g2d).getBounds();
        int textX = (w - stringBounds.width) / 2;
        int textY = (h - stringBounds.height) / 2 + fm.getAscent() - 2;

        // Text Glow (Colored shadow)
        if (isHovered) {
            g2d.setColor(new Color(neonColor.getRed(), neonColor.getGreen(), neonColor.getBlue(), 150));
            g2d.drawString(getText(), textX, textY);
            // Stronger white text on hover
            g2d.setColor(Color.WHITE);
        } else {
            // Subtle shadow normally
            g2d.setColor(new Color(0, 0, 0, 150));
            g2d.drawString(getText(), textX + 1, textY + 1);
            // Slightly colored text normally? No, keep white for contrast, maybe slightly
            // off-white
            g2d.setColor(new Color(240, 240, 240));
        }

        g2d.drawString(getText(), textX, textY);

        g2d.dispose();
    }
}
