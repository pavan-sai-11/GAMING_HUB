package project1;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TwoZeroFourEightPanel extends JPanel {

    private TicTacToeGUI parent;
    private Tile[][] tiles;
    private boolean isGameOver = false;
    private boolean isVictory = false;
    private int score = 0;
    private ParticleSystem particleSystem;
    private Timer timer; // For animations/particles

    private final int GRID_SIZE = 4;
    private final int TILE_SIZE = 100;
    private final int TILE_MARGIN = 15;

    public TwoZeroFourEightPanel(TicTacToeGUI parent) {
        this.parent = parent;
        setLayout(null); // Absolute for buttons
        setBackground(new Color(20, 20, 20));
        setFocusable(true);

        particleSystem = new ParticleSystem(800, 600);
        timer = new Timer(16, e -> {
            particleSystem.update();
            repaint();
        });
        timer.start();

        // Input
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (isGameOver) {
                    if (e.getKeyCode() == KeyEvent.VK_ENTER)
                        resetGame();
                    return;
                }

                boolean moved = false;
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_LEFT:
                        moved = moveLeft();
                        break;
                    case KeyEvent.VK_RIGHT:
                        moved = moveRight();
                        break;
                    case KeyEvent.VK_UP:
                        moved = moveUp();
                        break;
                    case KeyEvent.VK_DOWN:
                        moved = moveDown();
                        break;
                }

                if (moved) {
                    spawnTile();
                    SoundManager.playSound("click");
                    checkGameOver();
                    repaint();
                }
            }
        });

        // Back Button
        ModernButton backButton = new ModernButton("Main Menu", new Color(255, 50, 50));
        backButton.setBounds(10, 10, 150, 30);
        backButton.addActionListener(e -> {
            parent.showMainMenu();
        });
        add(backButton);

        resetGame();
    }

    public void startGame() {
        requestFocusInWindow();
        if (isGameOver)
            resetGame();
    }

    private void resetGame() {
        tiles = new Tile[GRID_SIZE][GRID_SIZE];
        score = 0;
        isGameOver = false;
        isVictory = false;
        spawnTile();
        spawnTile();
        repaint();
    }

    private void spawnTile() {
        List<Point> emptySpots = new ArrayList<>();
        for (int r = 0; r < GRID_SIZE; r++) {
            for (int c = 0; c < GRID_SIZE; c++) {
                if (tiles[r][c] == null)
                    emptySpots.add(new Point(r, c));
            }
        }

        if (!emptySpots.isEmpty()) {
            Point p = emptySpots.get(new Random().nextInt(emptySpots.size()));
            tiles[p.x][p.y] = new Tile(Math.random() < 0.9 ? 2 : 4);
        }
    }

    // --- Movement Logic ---
    // (Simplified for brevity, standard 2048 logic)
    private boolean moveLeft() {
        boolean moved = false;
        for (int r = 0; r < GRID_SIZE; r++) {
            // 1. Shift left
            for (int c = 1; c < GRID_SIZE; c++) {
                if (tiles[r][c] != null) {
                    int moveC = c;
                    while (moveC > 0 && tiles[r][moveC - 1] == null)
                        moveC--;
                    if (moveC != c) {
                        tiles[r][moveC] = tiles[r][c];
                        tiles[r][c] = null;
                        moved = true;
                    }
                }
            }
            // 2. Merge
            for (int c = 0; c < GRID_SIZE - 1; c++) {
                if (tiles[r][c] != null && tiles[r][c + 1] != null && tiles[r][c].value == tiles[r][c + 1].value) {
                    tiles[r][c].value *= 2;
                    tiles[r][c + 1] = null;
                    score += tiles[r][c].value;
                    if (tiles[r][c].value == 2048)
                        isVictory = true;
                    moved = true;
                }
            }
            // 3. Shift left again to fill gaps from merges
            for (int c = 1; c < GRID_SIZE; c++) {
                if (tiles[r][c] != null) {
                    int moveC = c;
                    while (moveC > 0 && tiles[r][moveC - 1] == null)
                        moveC--;
                    if (moveC != c) {
                        tiles[r][moveC] = tiles[r][c];
                        tiles[r][c] = null;
                        moved = true;
                    }
                }
            }
        }
        return moved;
    }

    private boolean moveRight() {
        rotateBoard();
        rotateBoard();
        boolean moved = moveLeft();
        rotateBoard();
        rotateBoard();
        return moved;
    }

    private boolean moveUp() {
        rotateBoard();
        rotateBoard();
        rotateBoard();
        boolean moved = moveLeft();
        rotateBoard();
        return moved;
    }

    private boolean moveDown() {
        rotateBoard();
        boolean moved = moveLeft();
        rotateBoard();
        rotateBoard();
        rotateBoard();
        return moved;
    }

    // Helper to rotate board 90 degrees clockwise (simplifies logic to just
    // "moveLeft")
    private void rotateBoard() {
        Tile[][] newTiles = new Tile[GRID_SIZE][GRID_SIZE];
        for (int r = 0; r < GRID_SIZE; r++) {
            for (int c = 0; c < GRID_SIZE; c++) {
                newTiles[c][GRID_SIZE - 1 - r] = tiles[r][c];
            }
        }
        tiles = newTiles;
    }

    private void checkGameOver() {
        // ... (Logic to check if no moves possible)
        // Check empty
        for (int r = 0; r < GRID_SIZE; r++)
            for (int c = 0; c < GRID_SIZE; c++)
                if (tiles[r][c] == null)
                    return;

        // Check neighbors
        for (int r = 0; r < GRID_SIZE; r++) {
            for (int c = 0; c < GRID_SIZE; c++) {
                int val = tiles[r][c].value;
                if (c < GRID_SIZE - 1 && tiles[r][c + 1].value == val)
                    return;
                if (r < GRID_SIZE - 1 && tiles[r + 1][c].value == val)
                    return;
            }
        }
        isGameOver = true;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw Background (Nebula style reuse)
        GradientPaint gp = new GradientPaint(0, 0, new Color(10, 20, 30), 0, getHeight(), new Color(30, 10, 30));
        g2d.setPaint(gp);
        g2d.fillRect(0, 0, getWidth(), getHeight());

        particleSystem.draw(g2d);

        // Calculate offset to center grid
        int totalSize = (TILE_SIZE + TILE_MARGIN) * GRID_SIZE + TILE_MARGIN;
        int startX = (getWidth() - totalSize) / 2;
        int startY = (getHeight() - totalSize) / 2;

        // Draw Grid Background
        g2d.setColor(new Color(50, 50, 50, 200));
        g2d.fillRoundRect(startX, startY, totalSize, totalSize, 15, 15);

        // Draw Tiles
        for (int r = 0; r < GRID_SIZE; r++) {
            for (int c = 0; c < GRID_SIZE; c++) {
                int x = startX + TILE_MARGIN + c * (TILE_SIZE + TILE_MARGIN);
                int y = startY + TILE_MARGIN + r * (TILE_SIZE + TILE_MARGIN);
                drawTile(g2d, tiles[r][c], x, y);
            }
        }

        // Score
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 30));
        g2d.setColor(Color.WHITE);
        g2d.drawString("Score: " + score, 20, 550);

        if (isGameOver) {
            drawOverlay(g2d, "GAME OVER", "Press ENTER to Restart");
        } else if (isVictory) {
            drawOverlay(g2d, "YOU WIN!", "Press ENTER to Restart");
        }
    }

    private void drawOverlay(Graphics2D g2d, String title, String sub) {
        g2d.setColor(new Color(0, 0, 0, 200));
        g2d.fillRect(0, 0, getWidth(), getHeight());

        g2d.setFont(new Font("Segoe UI", Font.BOLD, 60));
        g2d.setColor(Color.CYAN);
        FontMetrics fm = g2d.getFontMetrics();
        g2d.drawString(title, (getWidth() - fm.stringWidth(title)) / 2, getHeight() / 2 - 20);

        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 30));
        g2d.setColor(Color.WHITE);
        fm = g2d.getFontMetrics();
        g2d.drawString(sub, (getWidth() - fm.stringWidth(sub)) / 2, getHeight() / 2 + 40);
    }

    private void drawTile(Graphics2D g2d, Tile tile, int x, int y) {
        // Empty slot
        if (tile == null) {
            g2d.setColor(new Color(30, 30, 30));
            g2d.fillRoundRect(x, y, TILE_SIZE, TILE_SIZE, 10, 10);
            return;
        }

        // Tile Color (Neon scaling)
        Color bg;
        Color glow;
        switch (tile.value) {
            case 2:
                bg = new Color(238, 228, 218);
                glow = Color.WHITE;
                break;
            case 4:
                bg = new Color(237, 224, 200);
                glow = Color.YELLOW;
                break;
            case 8:
                bg = new Color(242, 177, 121);
                glow = Color.ORANGE;
                break;
            case 16:
                bg = new Color(245, 149, 99);
                glow = Color.RED;
                break;
            case 32:
                bg = new Color(246, 124, 95);
                glow = Color.RED;
                break;
            case 64:
                bg = new Color(246, 94, 59);
                glow = Color.RED;
                break;
            default:
                bg = new Color(237, 207, 114);
                glow = Color.CYAN;
                break;
        }

        // Neon Style Override
        g2d.setColor(new Color(bg.getRed(), bg.getGreen(), bg.getBlue(), 50)); // Dark Glassy Body
        g2d.fillRoundRect(x, y, TILE_SIZE, TILE_SIZE, 10, 10);

        // Glowing Border
        g2d.setStroke(new BasicStroke(3));
        g2d.setColor(glow);
        g2d.drawRoundRect(x, y, TILE_SIZE, TILE_SIZE, 10, 10);

        // Text
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 40));
        FontMetrics fm = g2d.getFontMetrics();
        String s = String.valueOf(tile.value);
        g2d.drawString(s, x + (TILE_SIZE - fm.stringWidth(s)) / 2, y + (TILE_SIZE + fm.getAscent()) / 2 - 5);

        // Text Glow
        g2d.setColor(new Color(glow.getRed(), glow.getGreen(), glow.getBlue(), 100));
        g2d.drawString(s, x + (TILE_SIZE - fm.stringWidth(s)) / 2, y + (TILE_SIZE + fm.getAscent()) / 2 - 5);
    }

    private static class Tile {
        int value;

        public Tile(int value) {
            this.value = value;
        }
    }
}
