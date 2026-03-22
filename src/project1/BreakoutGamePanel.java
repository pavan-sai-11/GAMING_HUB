package project1;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BreakoutGamePanel extends JPanel implements ActionListener {

    private TicTacToeGUI parent;
    private Timer timer;
    private boolean isRunning = false;
    private boolean isGameOver = false;
    private boolean isVictory = false;

    // Game Objects
    private Rectangle paddle;
    private Ellipse2D.Float ball;
    private float ballX, ballY, ballDX, ballDY;
    private List<Brick> bricks;
    private ParticleSystem particleSystem; // Use existing particle system for background
    private List<Spark> sparks; // Local sparks for brick breaking

    // Constants
    private final int PADDLE_WIDTH = 100;
    private final int PADDLE_HEIGHT = 15;
    private final int BALL_SIZE = 15;
    private final float BALL_SPEED = 9.0f; // Increased from 6.0f

    public BreakoutGamePanel(TicTacToeGUI parent) {
        this.parent = parent;
        setBackground(Color.BLACK);
        setPreferredSize(new Dimension(800, 600));
        setFocusable(true);
        setLayout(null); // Absolute positioning for UI buttons

        // Input
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                if (isRunning && !isGameOver) {
                    paddle.x = e.getX() - PADDLE_WIDTH / 2;
                    // Clamp paddle to screen
                    if (paddle.x < 0)
                        paddle.x = 0;
                    if (paddle.x + PADDLE_WIDTH > getWidth())
                        paddle.x = getWidth() - PADDLE_WIDTH;
                }
            }
        });

        // Initialize Game
        paddle = new Rectangle(350, 550, PADDLE_WIDTH, PADDLE_HEIGHT);
        ball = new Ellipse2D.Float(0, 0, BALL_SIZE, BALL_SIZE);
        bricks = new ArrayList<>();
        sparks = new ArrayList<>();
        particleSystem = new ParticleSystem(800, 600); // Standard background particles

        // Back Button
        ModernButton backButton = new ModernButton("Main Menu", new Color(255, 50, 50));
        backButton.setBounds(10, 10, 150, 30);
        backButton.addActionListener(e -> {
            stopGame();
            parent.showMainMenu();
        });
        add(backButton);

        // Reset Button (Only visible on Game Over)
        // We'll draw "Click to Restart" instead or add a button dynamically?
        // Let's add a button but hide it initially.
        // Actually, let's keep it simple: Click to start/restart.
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (!isRunning) {
                    startGame();
                } else if (isGameOver || isVictory) {
                    resetGame();
                    startGame();
                }
            }
        });

        timer = new Timer(16, this); // ~60 FPS
    }

    public void startGame() {
        if (!isRunning) {
            if (bricks.isEmpty())
                resetGame(); // Initial setup
            parent.setSize(816, 639); // Enforce size
            isRunning = true;
            isGameOver = false;
            isVictory = false;
            timer.start();
        }
    }

    public void stopGame() {
        isRunning = false;
        timer.stop();
    }

    private void resetGame() {
        // Reset Ball
        ballX = getWidth() / 2 - BALL_SIZE / 2;
        ballY = 400;
        // Randomize start direction slightly
        ballDX = (new Random().nextBoolean() ? 1 : -1) * (4 + new Random().nextFloat() * 3); // Faster X
        ballDY = -BALL_SPEED;

        // Reset Paddle
        paddle.x = getWidth() / 2 - PADDLE_WIDTH / 2;

        // Reset Bricks
        bricks.clear();
        int rows = 5;
        int cols = 10;
        int brickWidth = 70;
        int brickHeight = 25;
        int padding = 10;
        int startX = (800 - (cols * (brickWidth + padding))) / 2 + padding / 2;
        int startY = 80;

        Color[] rowColors = { Color.RED, Color.ORANGE, Color.YELLOW, Color.GREEN, Color.CYAN };

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                bricks.add(new Brick(
                        startX + j * (brickWidth + padding),
                        startY + i * (brickHeight + padding),
                        brickWidth,
                        brickHeight,
                        rowColors[i % rowColors.length]));
            }
        }

        sparks.clear();
        isGameOver = false;
        isVictory = false;
        repaint();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (isRunning && !isGameOver && !isVictory) {
            updateGame();
        }
        particleSystem.update();

        // Update sparks
        for (int i = 0; i < sparks.size(); i++) {
            Spark s = sparks.get(i);
            s.update();
            if (!s.isAlive()) {
                sparks.remove(i);
                i--;
            }
        }

        repaint();
    }

    private void updateGame() {
        // Move Ball
        ballX += ballDX;
        ballY += ballDY;

        // Wall Collisions
        if (ballX <= 0 || ballX + BALL_SIZE >= getWidth()) {
            ballDX = -ballDX;
            SoundManager.playSound("click"); // Reuse click sound for bounce
        }
        if (ballY <= 0) {
            ballDY = -ballDY;
            SoundManager.playSound("click");
        }
        if (ballY >= getHeight()) {
            isGameOver = true;
            SoundManager.playSound("click"); // Should be "gameover" but "click" works as generic
        }

        // Paddle Collision
        if (ball.getBounds2D().intersects(paddle)) {
            ballDY = -Math.abs(ballDY); // Always bounce up
            // Optional: Adjust angle based on where it hit the paddle
            float hitPoint = (ballX + BALL_SIZE / 2) - (paddle.x + PADDLE_WIDTH / 2);
            ballDX = hitPoint * 0.15f; // Sharper angle
            SoundManager.playSound("click");
        }

        ball.setFrame(ballX, ballY, BALL_SIZE, BALL_SIZE);

        // Brick Collision
        // Use a reverse loop so we can remove safely, but wait... collision might
        // happen with multiple?
        // Simple check first.
        Rectangle ballRect = ball.getBounds();
        for (int i = 0; i < bricks.size(); i++) {
            Brick b = bricks.get(i);
            if (!b.destroyed && b.rect.intersects(ballRect)) {
                b.destroyed = true;
                ballDY = -ballDY; // Simple bounce
                createSparks(b.rect.x + b.rect.width / 2, b.rect.y + b.rect.height / 2, b.color);
                SoundManager.playSound("click");
                // Check win
                checkVictory();
                break; // Only break one brick per frame to prevent weird physics tunneling
            }
        }
    }

    private void checkVictory() {
        boolean allDestroyed = true;
        for (Brick b : bricks) {
            if (!b.destroyed) {
                allDestroyed = false;
                break;
            }
        }
        if (allDestroyed) {
            isVictory = true;
        }
    }

    private void createSparks(int x, int y, Color color) {
        for (int i = 0; i < 10; i++) {
            sparks.add(new Spark(x, y, color));
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw Background (Nebula style reuse or simple dark?)
        // Let's use a simplified dark gradient
        GradientPaint gp = new GradientPaint(0, 0, new Color(10, 10, 20), 0, getHeight(), new Color(20, 0, 20));
        g2d.setPaint(gp);
        g2d.fillRect(0, 0, getWidth(), getHeight());

        particleSystem.draw(g2d);

        // Draw Bricks
        for (Brick b : bricks) {
            if (!b.destroyed) {
                // Neon Glow
                g2d.setColor(new Color(b.color.getRed(), b.color.getGreen(), b.color.getBlue(), 100));
                g2d.fillRoundRect(b.rect.x - 2, b.rect.y - 2, b.rect.width + 4, b.rect.height + 4, 10, 10);

                // Solid Brick
                g2d.setColor(b.color);
                g2d.fillRoundRect(b.rect.x, b.rect.y, b.rect.width, b.rect.height, 5, 5);

                // Highlight
                g2d.setColor(new Color(255, 255, 255, 100));
                g2d.drawRoundRect(b.rect.x, b.rect.y, b.rect.width, b.rect.height, 5, 5);
            }
        }

        // Draw Paddle
        g2d.setColor(Color.CYAN);
        g2d.fillRoundRect(paddle.x, paddle.y, paddle.width, paddle.height, 10, 10);
        g2d.setColor(new Color(0, 255, 255, 100)); // Glow
        g2d.drawRoundRect(paddle.x - 2, paddle.y - 2, paddle.width + 4, paddle.height + 4, 10, 10);

        // Draw Ball
        g2d.setColor(Color.WHITE);
        g2d.fill(ball);
        g2d.setColor(new Color(255, 255, 255, 100)); // Glow
        g2d.fillOval((int) ballX - 2, (int) ballY - 2, BALL_SIZE + 4, BALL_SIZE + 4);

        // Draw Sparks
        for (Spark s : sparks) {
            s.draw(g2d);
        }

        // Draw Game Over / Victory / Start Message
        if (!isRunning && !isGameOver && !isVictory) {
            drawCenteredString(g2d, "Click to Start", getHeight() / 2, 40, Color.WHITE);
        } else if (isGameOver) {
            drawCenteredString(g2d, "GAME OVER", getHeight() / 2, 50, Color.RED);
            drawCenteredString(g2d, "Click to Retry", getHeight() / 2 + 60, 30, Color.WHITE);
        } else if (isVictory) {
            drawCenteredString(g2d, "VICTORY!", getHeight() / 2, 50, Color.GREEN);
            drawCenteredString(g2d, "Click to Play Again", getHeight() / 2 + 60, 30, Color.WHITE);
        }
    }

    private void drawCenteredString(Graphics2D g2d, String text, int y, int size, Color color) {
        g2d.setFont(new Font("Segoe UI", Font.BOLD, size));
        g2d.setColor(color);
        FontMetrics fm = g2d.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(text)) / 2;
        g2d.drawString(text, x, y);
    }

    // Inner Classes
    private static class Brick {
        Rectangle rect;
        Color color;
        boolean destroyed = false;

        public Brick(int x, int y, int w, int h, Color color) {
            this.rect = new Rectangle(x, y, w, h);
            this.color = color;
        }
    }

    private static class Spark {
        float x, y, dx, dy;
        Color color;
        float life = 1.0f;

        public Spark(int x, int y, Color c) {
            this.x = x;
            this.y = y;
            this.color = c;
            Random r = new Random();
            this.dx = (r.nextFloat() - 0.5f) * 6;
            this.dy = (r.nextFloat() - 0.5f) * 6;
        }

        public void update() {
            x += dx;
            y += dy;
            life -= 0.05f;
        }

        public boolean isAlive() {
            return life > 0;
        }

        public void draw(Graphics2D g2d) {
            if (life <= 0)
                return;
            g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), (int) (255 * life)));
            g2d.fillOval((int) x, (int) y, 4, 4);
        }
    }
}
