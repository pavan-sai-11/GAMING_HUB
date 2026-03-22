package project1;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class SnakeGamePanel extends JPanel implements ActionListener {
    static final int SCREEN_WIDTH = 800; // Updated to match frame size
    static final int SCREEN_HEIGHT = 600;
    static final int UNIT_SIZE = 25;
    static final int GAME_UNITS = (SCREEN_WIDTH * SCREEN_HEIGHT) / (UNIT_SIZE * UNIT_SIZE);
    static final int DELAY = 100;

    final int[] x = new int[GAME_UNITS];
    final int[] y = new int[GAME_UNITS];
    int bodyParts = 6;
    int applesEaten = 0;
    java.util.ArrayList<Point> apples = new java.util.ArrayList<>();
    char direction = 'R';
    boolean running = false;
    Timer timer;
    Random random;

    TicTacToeGUI parent;
    JButton backButton;

    public SnakeGamePanel(TicTacToeGUI parent) {
        this.parent = parent;
        random = new Random();
        setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        setBackground(Color.black);
        setFocusable(true);
        setLayout(null);
        addKeyListener(new MyKeyAdapter());

        backButton = new ModernButton("⬅ Main Menu", new Color(200, 50, 50));
        backButton.setBounds(10, 10, 150, 30);
        backButton.addActionListener(e -> {
            stopGame();
            parent.showMainMenu();
        });
        add(backButton);
    }

    public void startGame() {
        bodyParts = 6;
        applesEaten = 0;
        direction = 'R';
        for (int i = 0; i < GAME_UNITS; i++) {
            x[i] = 0;
            y[i] = 0;
        }
        apples.clear();
        newApple(); // Initial batch
        running = true;
        timer = new Timer(DELAY, this);
        timer.start();
    }

    public void stopGame() {
        running = false;
        if (timer != null) {
            timer.stop();
        }
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        draw(g2d);
    }

    public void draw(Graphics2D g) {
        // Draw Background
        // Gradient background
        GradientPaint bgGradient = new GradientPaint(0, 0, new Color(20, 30, 40), 0, SCREEN_HEIGHT,
                new Color(40, 50, 60));
        g.setPaint(bgGradient);
        g.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);

        // Grid lines
        g.setColor(new Color(255, 255, 255, 10)); // Very subtle white grid
        for (int i = 0; i < SCREEN_WIDTH / UNIT_SIZE; i++) {
            g.drawLine(i * UNIT_SIZE, 0, i * UNIT_SIZE, SCREEN_HEIGHT);
        }
        for (int i = 0; i < SCREEN_HEIGHT / UNIT_SIZE; i++) {
            g.drawLine(0, i * UNIT_SIZE, SCREEN_WIDTH, i * UNIT_SIZE);
        }

        if (running) {
            // Draw Apples
            for (Point apple : apples) {
                g.setColor(new Color(255, 50, 50));
                g.fillOval(apple.x + 2, apple.y + 2, UNIT_SIZE - 4, UNIT_SIZE - 4);
                // Shine on apple
                g.setColor(new Color(255, 150, 150));
                g.fillOval(apple.x + 5, apple.y + 5, 8, 8);
                // Leaf
                g.setColor(new Color(50, 200, 50));
                g.fillOval(apple.x + 10, apple.y - 2, 8, 5);
            }

            // Draw Snake
            for (int i = 0; i < bodyParts; i++) {
                if (i == 0) {
                    // Head - Color changes slightly based on level too, or stays distinctive
                    g.setColor(new Color(0, 255, 100)); // Bright green head
                    g.fillRoundRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE, 10, 10);

                    // Eyes
                    g.setColor(Color.BLACK);
                    // Determine eye position based on direction is a bit complex without more
                    // state,
                    // but we can just draw generic eyes or try to be smart.
                    // Simple "looking forward" eyes:
                    int eyeSize = 4;
                    switch (direction) {
                        case 'R':
                            g.fillOval(x[i] + UNIT_SIZE - 8, y[i] + 5, eyeSize, eyeSize);
                            g.fillOval(x[i] + UNIT_SIZE - 8, y[i] + 15, eyeSize, eyeSize);
                            break;
                        case 'L':
                            g.fillOval(x[i] + 4, y[i] + 5, eyeSize, eyeSize);
                            g.fillOval(x[i] + 4, y[i] + 15, eyeSize, eyeSize);
                            break;
                        case 'U':
                            g.fillOval(x[i] + 5, y[i] + 4, eyeSize, eyeSize);
                            g.fillOval(x[i] + 15, y[i] + 4, eyeSize, eyeSize);
                            break;
                        case 'D':
                            g.fillOval(x[i] + 5, y[i] + UNIT_SIZE - 8, eyeSize, eyeSize);
                            g.fillOval(x[i] + 15, y[i] + UNIT_SIZE - 8, eyeSize, eyeSize);
                            break;
                    }

                } else {
                    // Body - Gradient from head color to tail
                    // Dynamic Color based on applesEaten
                    float hueBase = 0.35f; // Initial Green
                    // Change hue every 5 apples
                    hueBase = (0.35f + (applesEaten / 5) * 0.15f) % 1.0f;

                    float saturation = 1.0f;
                    float brightness = 1.0f - ((float) i / bodyParts) * 0.5f; // Darken towards tail
                    g.setColor(Color.getHSBColor(hueBase, saturation, brightness));
                    g.fillRoundRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE, 8, 8);
                }
            }

            // Score HUD
            g.setColor(new Color(255, 255, 255, 200));
            g.setFont(new Font("Segoe UI", Font.BOLD, 20));
            FontMetrics metrics = getFontMetrics(g.getFont());
            String scoreText = "Score: " + applesEaten;
            g.drawString(scoreText, SCREEN_WIDTH - metrics.stringWidth(scoreText) - 20, 30);

        } else {
            gameOver(g);
        }
    }

    public void gameOver(Graphics2D g) {
        // Overlay
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);

        // Game Over Text
        g.setColor(Color.red);
        g.setFont(new Font("Segoe UI", Font.BOLD, 75));
        FontMetrics metrics1 = getFontMetrics(g.getFont());
        String msg1 = "Game Over";
        g.drawString(msg1, (SCREEN_WIDTH - metrics1.stringWidth(msg1)) / 2, SCREEN_HEIGHT / 2 - 50);

        // Score Text
        g.setColor(Color.white);
        g.setFont(new Font("Segoe UI", Font.BOLD, 30));
        FontMetrics metrics2 = getFontMetrics(g.getFont());
        String msg2 = "Score: " + applesEaten;
        g.drawString(msg2, (SCREEN_WIDTH - metrics2.stringWidth(msg2)) / 2, SCREEN_HEIGHT / 2 + 20);

        // Restart Prompt
        g.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        FontMetrics metrics3 = getFontMetrics(g.getFont());
        String msg3 = "Press SPACE to Restart"; // We'll need to implement key restart
        g.drawString(msg3, (SCREEN_WIDTH - metrics3.stringWidth(msg3)) / 2, SCREEN_HEIGHT / 2 + 60);
    }

    public void newApple() {
        // Ensure we always have at least 10 apples on screen
        while (apples.size() < 10) {
            boolean valid = false;
            int ax = 0, ay = 0;
            while (!valid) {
                ax = random.nextInt(SCREEN_WIDTH / UNIT_SIZE) * UNIT_SIZE;
                ay = random.nextInt(SCREEN_HEIGHT / UNIT_SIZE) * UNIT_SIZE;

                valid = true;
                // Check snake collision
                for (int i = 0; i < bodyParts; i++) {
                    if (x[i] == ax && y[i] == ay) {
                        valid = false;
                        break;
                    }
                }
                // Check other apples collision
                if (valid) {
                    for (Point apple : apples) {
                        if (apple.x == ax && apple.y == ay) {
                            valid = false;
                            break;
                        }
                    }
                }
            }
            apples.add(new Point(ax, ay));
        }
    }

    public void move() {
        for (int i = bodyParts; i > 0; i--) {
            x[i] = x[i - 1];
            y[i] = y[i - 1];
        }

        switch (direction) {
            case 'U':
                y[0] -= UNIT_SIZE;
                break;
            case 'D':
                y[0] += UNIT_SIZE;
                break;
            case 'L':
                x[0] -= UNIT_SIZE;
                break;
            case 'R':
                x[0] += UNIT_SIZE;
                break;
        }

        // Wall Wrapping
        if (x[0] < 0) {
            x[0] = SCREEN_WIDTH - UNIT_SIZE;
        } else if (x[0] >= SCREEN_WIDTH) {
            x[0] = 0;
        }

        if (y[0] < 0) {
            y[0] = SCREEN_HEIGHT - UNIT_SIZE;
        } else if (y[0] >= SCREEN_HEIGHT) {
            y[0] = 0;
        }
    }

    public void checkApple() {
        for (int i = 0; i < apples.size(); i++) {
            Point apple = apples.get(i);
            if (x[0] == apple.x && y[0] == apple.y) {
                // Initialize the new body part to the current last part to avoid 0,0 collision
                x[bodyParts] = x[bodyParts - 1];
                y[bodyParts] = y[bodyParts - 1];

                bodyParts++;
                applesEaten++;
                apples.remove(i);
                newApple(); // Respawn to maintain count
                break; // Only eat one apple per tick (conceptually)
            }
        }
    }

    public void checkCollisions() {
        for (int i = bodyParts; i > 0; i--) {
            if (x[0] == x[i] && y[0] == y[i]) {
                running = false;
                break;
            }
        }
        // Removed wall collision checks to allow wrapping

        if (!running) {
            timer.stop();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (running) {
            move();
            checkApple();
            checkCollisions();
        }
        repaint();
    }

    public class MyKeyAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            int key = e.getKeyCode();
            if (!running && key == KeyEvent.VK_SPACE) {
                startGame();
            }
            switch (key) {
                case KeyEvent.VK_LEFT:
                    if (direction != 'R')
                        direction = 'L';
                    break;
                case KeyEvent.VK_RIGHT:
                    if (direction != 'L')
                        direction = 'R';
                    break;
                case KeyEvent.VK_UP:
                    if (direction != 'D')
                        direction = 'U';
                    break;
                case KeyEvent.VK_DOWN:
                    if (direction != 'U')
                        direction = 'D';
                    break;
            }
        }
    }
}