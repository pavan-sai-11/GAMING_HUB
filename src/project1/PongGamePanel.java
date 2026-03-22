package project1;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class PongGamePanel extends JPanel implements ActionListener, KeyListener {

    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private static final int PADDLE_WIDTH = 25;
    private static final int PADDLE_HEIGHT = 100;
    private static final int BALL_SIZE = 20;

    private int paddle1Y = HEIGHT / 2 - PADDLE_HEIGHT / 2;
    private int paddle2Y = HEIGHT / 2 - PADDLE_HEIGHT / 2;
    private int ballX = WIDTH / 2 - BALL_SIZE / 2;
    private int ballY = HEIGHT / 2 - BALL_SIZE / 2;
    private int ballXSpeed = 5;
    private int ballYSpeed = 5;

    private int score1 = 0;
    private int score2 = 0;

    private Timer timer;
    private boolean gameRunning = false;
    private TicTacToeGUI parent; // Added this field as per diff

    // Key states
    private boolean wPressed = false;
    private boolean sPressed = false;
    private boolean upPressed = false;
    private boolean downPressed = false;
    private java.util.ArrayList<Point> ballTrail;
    private ParticleSystem particleSystem; // Added this field

    public PongGamePanel(TicTacToeGUI parent) {
        ballTrail = new java.util.ArrayList<>();
        this.parent = parent; // Initialized parent field
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);

        timer = new Timer(10, this);

        particleSystem = new ParticleSystem(WIDTH, HEIGHT); // Initialized particleSystem

        ModernButton backButton = new ModernButton("⬅ Back", new Color(200, 50, 50));
        backButton.setBounds(10, 10, 80, 30);
        backButton.addActionListener(e -> {
            stopGame();
            parent.showMainMenu();
        });
        setLayout(null); // Using absolute positioning for the button overlay
        add(backButton);
    }

    public void startGame() {
        gameRunning = true;
        score1 = 0;
        score2 = 0;
        resetBall();
        timer.start();
        requestFocusInWindow();
    }

    public void stopGame() {
        gameRunning = false;
        timer.stop();
    }

    private void resetBall() {
        ballX = WIDTH / 2 - BALL_SIZE / 2;
        ballY = HEIGHT / 2 - BALL_SIZE / 2;
        // Randomize start direction
        ballXSpeed = (Math.random() > 0.5 ? 1 : -1) * 5;
        ballYSpeed = (Math.random() > 0.5 ? 1 : -1) * 5;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (gameRunning) {
            movePaddles();
            moveBall();
            checkCollisions();
            if (particleSystem != null) { // Update particle system if it exists
                particleSystem.update();
            }
            repaint();
        }
    }

    private void movePaddles() {
        if (wPressed && paddle1Y > 0)
            paddle1Y -= 5;
        if (sPressed && paddle1Y < HEIGHT - PADDLE_HEIGHT)
            paddle1Y += 5;
        if (upPressed && paddle2Y > 0)
            paddle2Y -= 5;
        if (downPressed && paddle2Y < HEIGHT - PADDLE_HEIGHT)
            paddle2Y += 5;
    }

    private void moveBall() {
        ballX += ballXSpeed;
        ballY += ballYSpeed;
    }

    private void checkCollisions() {
        // Wall collisions (Top/Bottom)
        if (ballY <= 0 || ballY >= HEIGHT - BALL_SIZE) {
            ballYSpeed = -ballYSpeed;
        }

        // Paddle Collisions
        if (new Rectangle(ballX, ballY, BALL_SIZE, BALL_SIZE)
                .intersects(new Rectangle(0, paddle1Y, PADDLE_WIDTH, PADDLE_HEIGHT))) {
            ballXSpeed = Math.abs(ballXSpeed) + 1; // Increase speed slightly
            SoundManager.playSound("hit");
        }
        if (new Rectangle(ballX, ballY, BALL_SIZE, BALL_SIZE)
                .intersects(new Rectangle(WIDTH - PADDLE_WIDTH, paddle2Y, PADDLE_WIDTH, PADDLE_HEIGHT))) {
            ballXSpeed = -(Math.abs(ballXSpeed) + 1);
            SoundManager.playSound("hit");
        }

        // Scoring
        if (ballX < 0) {
            score2++;
            SoundManager.playSound("score");
            resetBall();
        }
        if (ballX > WIDTH) {
            score1++;
            SoundManager.playSound("score");
            resetBall();
        }

        // Update Trail
        ballTrail.add(new Point(ballX, ballY));
        if (ballTrail.size() > 10) {
            ballTrail.remove(0);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // Gradient Background
        Color color1 = new Color(10, 10, 30);
        Color color2 = new Color(20, 0, 40);
        GradientPaint gp = new GradientPaint(0, 0, color1, WIDTH, HEIGHT, color2);
        g2d.setPaint(gp);
        g2d.fillRect(0, 0, WIDTH, HEIGHT);

        if (particleSystem != null) {
            particleSystem.draw(g2d);
        }

        // Draw Trail
        for (int i = 0; i < ballTrail.size(); i++) {
            Point p = ballTrail.get(i);
            float alpha = (float) i / ballTrail.size();
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2d.setColor(Color.WHITE);
            g2d.fillOval(p.x, p.y, BALL_SIZE, BALL_SIZE);
        }
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));

        // Draw Net
        g.setColor(Color.WHITE);
        for (int i = 0; i < HEIGHT; i += 50) {
            g.fillRect(WIDTH / 2 - 2, i, 4, 20);
        }

        // Draw Paddles
        g2d.setColor(new Color(0, 255, 255)); // Cyan Neon
        g2d.fillRoundRect(0, paddle1Y, PADDLE_WIDTH, PADDLE_HEIGHT, 10, 10);
        g2d.setColor(new Color(255, 0, 255)); // Magenta Neon
        g2d.fillRoundRect(WIDTH - PADDLE_WIDTH, paddle2Y, PADDLE_WIDTH, PADDLE_HEIGHT, 10, 10);

        // Draw Ball
        g2d.setColor(Color.YELLOW);
        g2d.fillOval(ballX, ballY, BALL_SIZE, BALL_SIZE);
        // Glow center
        g2d.setColor(Color.WHITE);
        g2d.fillOval(ballX + 5, ballY + 5, BALL_SIZE - 10, BALL_SIZE - 10);

        // Draw Score
        g.setFont(new Font("Consolas", Font.BOLD, 50));
        g.drawString(String.valueOf(score1), WIDTH / 4, 50);
        g.drawString(String.valueOf(score2), 3 * WIDTH / 4, 50);

        // Instructions
        if (!gameRunning) {
            g.setFont(new Font("Arial", Font.PLAIN, 20));
            g.drawString("Press Start to Play", WIDTH / 2 - 80, HEIGHT / 2);
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_W:
                wPressed = true;
                break;
            case KeyEvent.VK_S:
                sPressed = true;
                break;
            case KeyEvent.VK_UP:
                upPressed = true;
                break;
            case KeyEvent.VK_DOWN:
                downPressed = true;
                break;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_W:
                wPressed = false;
                break;
            case KeyEvent.VK_S:
                sPressed = false;
                break;
            case KeyEvent.VK_UP:
                upPressed = false;
                break;
            case KeyEvent.VK_DOWN:
                downPressed = false;
                break;
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }
}
