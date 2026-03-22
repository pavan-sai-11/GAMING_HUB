package project1;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;

public class GamePanel extends JPanel implements ActionListener {

    public enum Difficulty {
        EASY, MEDIUM, HARD
    }

    private final int BOARD_SIZE = 3;
    private JButton[][] buttons = new JButton[BOARD_SIZE][BOARD_SIZE];
    private boolean playerTurn = true; // true for X (Player), false for O (AI/Player 2)
    private boolean gameWon = false;
    private boolean isSinglePlayer = false;
    private Difficulty difficulty = Difficulty.EASY;
    private TicTacToeGUI parent;
    private JLabel statusLabel;
    private ParticleSystem particleSystem;

    public GamePanel(TicTacToeGUI parent) {
        this.parent = parent;
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(800, 600));

        particleSystem = new ParticleSystem(800, 600);
        Timer particleTimer = new Timer(16, e -> {
            if (particleSystem != null)
                particleSystem.update();
            repaint();
        });
        particleTimer.start();
        setBackground(new Color(50, 50, 50));

        // Top Status Panel
        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(30, 30, 30));
        statusLabel = new JLabel("Tic Tac Toe - Player X's Turn");
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 20));
        topPanel.add(statusLabel);
        add(topPanel, BorderLayout.NORTH);

        // Game Board
        // Game Board
        JPanel boardPanel = new JPanel();
        boardPanel.setOpaque(false);
        boardPanel.setLayout(new GridLayout(BOARD_SIZE, BOARD_SIZE, 10, 10)); // Added gap
        boardPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                buttons[i][j] = new JButton("");
                buttons[i][j].setFont(new Font("Segoe UI", Font.BOLD, 80));
                buttons[i][j].setFocusPainted(false);
                buttons[i][j].setBackground(new Color(60, 60, 60, 200)); // Semi-transparent
                buttons[i][j].setForeground(Color.WHITE);
                buttons[i][j].setBorder(BorderFactory.createLineBorder(new Color(100, 100, 100)));
                buttons[i][j].addActionListener(this);
                boardPanel.add(buttons[i][j]);
            }
        }
        add(boardPanel, BorderLayout.CENTER);

        // Client Panel for Back Button
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(30, 30, 30));

        ModernButton backButton = new ModernButton("⬅ Main Menu", new Color(200, 50, 50));
        backButton.setPreferredSize(new Dimension(200, 50));
        backButton.addActionListener(e -> parent.showMainMenu());

        ModernButton resetButton = new ModernButton("Reset Game", new Color(50, 200, 50));
        resetButton.setPreferredSize(new Dimension(200, 50));
        resetButton.addActionListener(e -> startNewGame());

        bottomPanel.add(backButton);
        bottomPanel.add(resetButton);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    public void setSinglePlayer(boolean singlePlayer) {
        this.isSinglePlayer = singlePlayer;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public void startNewGame() {
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                buttons[i][j].setText("");
                buttons[i][j].setBackground(new Color(60, 60, 60, 200)); // Reset with transparency
            }
        }
        playerTurn = true;
        gameWon = false;
        statusLabel.setText(isSinglePlayer ? "Your Turn (X)" : "Player X's Turn");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() instanceof JButton) {
            JButton clickedButton = (JButton) e.getSource();

            if (clickedButton.getText().equals("") && !gameWon) {
                if (isSinglePlayer && !playerTurn)
                    return; // Prevent clicking during AI turn

                clickedButton.setText(playerTurn ? "X" : "O");
                clickedButton.setForeground(playerTurn ? new Color(0, 255, 255) : new Color(255, 0, 255)); // Cyan vs
                                                                                                           // Magenta

                checkWin();

                if (!gameWon) {
                    playerTurn = !playerTurn;
                    statusLabel.setText(isSinglePlayer ? "Computer's Turn..."
                            : ("Turn: " + (playerTurn ? "Player X" : "Player O")));
                    SoundManager.playSound("click");

                    if (isSinglePlayer && !playerTurn) {
                        // Slight delay for AI feel
                        Timer aiTimer = new Timer(500, evt -> {
                            computerMove();
                            ((Timer) evt.getSource()).stop();
                        });
                        aiTimer.setRepeats(false);
                        aiTimer.start();
                    }
                }
            }
        }
    }

    private void computerMove() {
        if (gameWon)
            return;

        // Implement AI based on difficulty
        if (difficulty == Difficulty.EASY) {
            makeRandomMove();
        } else if (difficulty == Difficulty.MEDIUM) {
            // Try to win or block, else random
            if (!makeBestMove(false)) { // false for non-perfect (just win/block immediate)
                makeRandomMove();
            }
        } else {
            // Hard - Minimax
            makeBestMove(true);
        }

        checkWin();
        if (!gameWon) {
            playerTurn = true;
            statusLabel.setText("Your Turn (X)");
        }
    }

    private void makeRandomMove() {
        java.util.List<JButton> available = new java.util.ArrayList<>();
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                if (buttons[i][j].getText().isEmpty()) {
                    available.add(buttons[i][j]);
                }
            }
        }
        if (!available.isEmpty()) {
            Random r = new Random();
            JButton move = available.get(r.nextInt(available.size()));
            move.setText("O");
            move.setForeground(new Color(255, 0, 255));
            SoundManager.playSound("click");
        }
    }

    private boolean makeBestMove(boolean useMinimax) {
        // Simplified Minimax implementation or Heuristic for 3x3
        int bestScore = Integer.MIN_VALUE;
        int moveI = -1;
        int moveJ = -1;

        // If not using full minimax (Medium), just check for immediate win/loss
        if (!useMinimax) {
            // Check for winning move
            for (int i = 0; i < BOARD_SIZE; i++) {
                for (int j = 0; j < BOARD_SIZE; j++) {
                    if (buttons[i][j].getText().isEmpty()) {
                        buttons[i][j].setText("O");
                        if (checkWinSim("O")) {
                            buttons[i][j].setForeground(new Color(255, 0, 255));
                            SoundManager.playSound("click");
                            return true;
                        }
                        buttons[i][j].setText("");
                    }
                }
            }
            // Check for blocking move
            for (int i = 0; i < BOARD_SIZE; i++) {
                for (int j = 0; j < BOARD_SIZE; j++) {
                    if (buttons[i][j].getText().isEmpty()) {
                        buttons[i][j].setText("X");
                        if (checkWinSim("X")) {
                            buttons[i][j].setText("O");
                            buttons[i][j].setForeground(new Color(255, 0, 255));
                            SoundManager.playSound("click");
                            return true;
                        }
                        buttons[i][j].setText("");
                    }
                }
            }
            return false;
        }

        // Full Minimax for Hard
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                if (buttons[i][j].getText().isEmpty()) {
                    buttons[i][j].setText("O");
                    int score = minimax(buttons, 0, false);
                    buttons[i][j].setText("");
                    if (score > bestScore) {
                        bestScore = score;
                        moveI = i;
                        moveJ = j;
                    }
                }
            }
        }

        if (moveI != -1) {
            buttons[moveI][moveJ].setText("O");
            buttons[moveI][moveJ].setForeground(new Color(255, 0, 255));
            SoundManager.playSound("click");
            return true;
        }
        return false;
    }

    private int minimax(JButton[][] board, int depth, boolean isMaximizing) {
        if (checkWinSim("O"))
            return 10 - depth;
        if (checkWinSim("X"))
            return depth - 10;
        if (isBoardFull())
            return 0;

        if (isMaximizing) {
            int bestScore = Integer.MIN_VALUE;
            for (int i = 0; i < BOARD_SIZE; i++) {
                for (int j = 0; j < BOARD_SIZE; j++) {
                    if (board[i][j].getText().isEmpty()) {
                        board[i][j].setText("O");
                        int score = minimax(board, depth + 1, false);
                        board[i][j].setText("");
                        bestScore = Math.max(score, bestScore);
                    }
                }
            }
            return bestScore;
        } else {
            int bestScore = Integer.MAX_VALUE;
            for (int i = 0; i < BOARD_SIZE; i++) {
                for (int j = 0; j < BOARD_SIZE; j++) {
                    if (board[i][j].getText().isEmpty()) {
                        board[i][j].setText("X");
                        int score = minimax(board, depth + 1, true);
                        board[i][j].setText("");
                        bestScore = Math.min(score, bestScore);
                    }
                }
            }
            return bestScore;
        }
    }

    private boolean checkWinSim(String player) {
        // Rows & Cols
        for (int i = 0; i < 3; i++) {
            if (buttons[i][0].getText().equals(player) && buttons[i][1].getText().equals(player)
                    && buttons[i][2].getText().equals(player))
                return true;
            if (buttons[0][i].getText().equals(player) && buttons[1][i].getText().equals(player)
                    && buttons[2][i].getText().equals(player))
                return true;
        }
        // Diagonals
        if (buttons[0][0].getText().equals(player) && buttons[1][1].getText().equals(player)
                && buttons[2][2].getText().equals(player))
            return true;
        if (buttons[0][2].getText().equals(player) && buttons[1][1].getText().equals(player)
                && buttons[2][0].getText().equals(player))
            return true;
        return false;
    }

    private boolean isBoardFull() {
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                if (buttons[i][j].getText().isEmpty())
                    return false;
            }
        }
        return true;
    }

    private void checkWin() {
        // Check Rows & Columns
        for (int i = 0; i < BOARD_SIZE; i++) {
            if (checkLine(buttons[i][0], buttons[i][1], buttons[i][2]))
                return;
            if (checkLine(buttons[0][i], buttons[1][i], buttons[2][i]))
                return;
        }
        // Check Diagonals
        if (checkLine(buttons[0][0], buttons[1][1], buttons[2][2]))
            return;
        if (checkLine(buttons[0][2], buttons[1][1], buttons[2][0]))
            return;

        // Check Draw
        boolean draw = true;
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                if (buttons[i][j].getText().isEmpty()) {
                    draw = false;
                    break;
                }
            }
        }
        if (draw && !gameWon) {
            statusLabel.setText("Game Draw!");
            SoundManager.playSound("gameover");
        }
    }

    private boolean checkLine(JButton b1, JButton b2, JButton b3) {
        if (!b1.getText().isEmpty() &&
                b1.getText().equals(b2.getText()) &&
                b2.getText().equals(b3.getText())) {

            gameWon = true;
            String winner = b1.getText();
            statusLabel.setText("Player " + winner + " Wins!");
            SoundManager.playSound("score");

            Color winColor = new Color(50, 200, 50);
            b1.setBackground(winColor);
            b2.setBackground(winColor);
            b3.setBackground(winColor);

            // disableBoard(); // Removed to preserve visual style
            return true;
        }
        return false;
    }

}