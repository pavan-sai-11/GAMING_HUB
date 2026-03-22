package project1;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class FlappyBirdPanel extends JPanel implements ActionListener, KeyListener, MouseListener {

    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private static final int BIRD_SIZE = 20;
    private static final int PIPE_WIDTH = 50;
    private static final int PIPE_GAP = 220;
    private static final int PIPE_SPEED = 5;
    private int birdY = HEIGHT / 2;
    private int birdVelocity = 0;
    private int gravity = 1;
    private int score = 0;

    private ArrayList<Rectangle> pipes;
    private Random random;
    private Timer timer;
    private boolean gameRunning = false;
    private boolean gameOver = false;

    public FlappyBirdPanel(TicTacToeGUI parent) {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.CYAN);
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(this);

        pipes = new ArrayList<>();
        random = new Random();
        timer = new Timer(20, this);

        ModernButton backButton = new ModernButton("⬅ Back", new Color(200, 50, 50));
        backButton.setBounds(10, 10, 80, 30);
        backButton.addActionListener(e -> {
            stopGame();
            parent.showMainMenu();
        });
        setLayout(null);
        add(backButton);
    }

    public void startGame() {
        birdY = HEIGHT / 2;
        birdVelocity = 0;
        score = 0;
        pipes.clear();
        addPipe(true);
        addPipe(true);
        addPipe(true);
        addPipe(true);

        gameRunning = true;
        gameOver = false;
        timer.start();
        requestFocusInWindow();
    }

    public void stopGame() {
        gameRunning = false;
        timer.stop();
    }

    private void addPipe(boolean start) {
        // int space = 300; // Removed unused variable
        int height = 50 + random.nextInt(300);

        if (start) {
            pipes.add(
                    new Rectangle(WIDTH + PIPE_WIDTH + pipes.size() * 300, HEIGHT - height - 120, PIPE_WIDTH, height));
            pipes.add(new Rectangle(WIDTH + PIPE_WIDTH + (pipes.size() - 1) * 300, 0, PIPE_WIDTH,
                    HEIGHT - height - PIPE_GAP));
        } else {
            pipes.add(new Rectangle(pipes.get(pipes.size() - 1).x + 300, HEIGHT - height - 120, PIPE_WIDTH, height));
            pipes.add(new Rectangle(pipes.get(pipes.size() - 1).x, 0, PIPE_WIDTH, HEIGHT - height - PIPE_GAP));
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (gameRunning) {
            move();
            repaint();
        }
    }

    private void move() {
        birdVelocity += gravity;
        birdY += birdVelocity;

        for (int i = 0; i < pipes.size(); i++) {
            Rectangle pipe = pipes.get(i);
            pipe.x -= PIPE_SPEED;
        }

        for (int i = 0; i < pipes.size(); i++) {
            Rectangle pipe = pipes.get(i);
            if (pipe.x + pipe.width < 0) {
                pipes.remove(pipe);
                if (pipe.y == 0) {
                    addPipe(false);
                }
            }
        }

        // Collision detection
        Rectangle birdRect = new Rectangle(100, birdY, BIRD_SIZE, BIRD_SIZE);
        for (Rectangle pipe : pipes) {
            if (pipe.intersects(birdRect)) {
                gameOver = true;
                gameRunning = false;
                SoundManager.playSound("gameover");
            }
        }

        if (birdY > HEIGHT || birdY < 0) {
            gameOver = true;
            gameRunning = false;
            SoundManager.playSound("gameover");
        }

        if (!gameOver) {
            score++;
            if (score % 50 == 0)
                SoundManager.playSound("score"); // Play sound every 50 ticks (approx passing a pipe)
        }
    }

    private void jump() {
        if (!gameRunning && !gameOver) {
            startGame();
        } else if (gameOver) {
            startGame();
        } else {
            birdVelocity = -15;
            SoundManager.playSound("jump");
        }
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Ground
        g.setColor(Color.ORANGE);
        g.fillRect(0, HEIGHT - 120, WIDTH, 120);
        g.setColor(Color.GREEN);
        g.fillRect(0, HEIGHT - 120, WIDTH, 20);

        // Bird - Yellow "Bird" with eye
        g.setColor(Color.YELLOW);
        g.fillOval(100, birdY, BIRD_SIZE, BIRD_SIZE);
        g.setColor(Color.WHITE);
        g.fillOval(100 + 12, birdY + 4, 8, 8); // Eye white
        g.setColor(Color.BLACK);
        g.fillOval(100 + 15, birdY + 6, 3, 3); // Pupil
        g.setColor(Color.ORANGE);
        g.fillOval(100 + 15, birdY + 10, 8, 4); // Beak

        // Pipes - Gradient Green
        for (Rectangle pipe : pipes) {
            GradientPaint pipeGradient = new GradientPaint(pipe.x, pipe.y, new Color(50, 205, 50), pipe.x + PIPE_WIDTH,
                    pipe.y, new Color(34, 139, 34));
            Graphics2D g2d = (Graphics2D) g;
            g2d.setPaint(pipeGradient);
            g2d.fillRoundRect(pipe.x, pipe.y, pipe.width, pipe.height, 10, 10);
            // Pipe Cap
            g2d.setColor(new Color(34, 139, 34));
            g2d.drawRoundRect(pipe.x, pipe.y, pipe.width, pipe.height, 10, 10);
        }

        // Score
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 100));
        g.drawString(String.valueOf(score / 50), WIDTH / 2 - 25, 100);

        if (gameOver) {
            HighScoreManager.setHighScore("FlappyBird", score);
            int highScore = HighScoreManager.getHighScore("FlappyBird");

            g.setColor(new Color(0, 0, 0, 150));
            g.fillRect(0, 0, WIDTH, HEIGHT);

            g.setColor(Color.WHITE);
            g.setFont(new Font("Segoe UI", Font.BOLD, 80));
            // Centering text logic could be improved, but hardcoded for now
            g.drawString("GAME OVER", WIDTH / 2 - 220, HEIGHT / 2 - 50);

            g.setFont(new Font("Segoe UI", Font.BOLD, 40));
            g.drawString("Score: " + score, WIDTH / 2 - 100, HEIGHT / 2 + 20);
            g.drawString("Best: " + highScore, WIDTH / 2 - 100, HEIGHT / 2 + 70);

            g.setFont(new Font("Segoe UI", Font.PLAIN, 24));
            g.drawString("Press SPACE or Click to Restart", WIDTH / 2 - 160, HEIGHT / 2 + 130);
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            jump();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        jump();
    }

    @Override
    public void mousePressed(MouseEvent e) {
    }

    @Override
    public void mouseReleased(MouseEvent e) {
    }

    @Override
    public void mouseEntered(MouseEvent e) {
    }

    @Override
    public void mouseExited(MouseEvent e) {
    }
}
