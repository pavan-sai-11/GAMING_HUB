package project1;

import javax.swing.*;
import java.awt.*;

public class TicTacToeGUI extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private MainMenuPanel mainMenuPanel;
    private GameModeSelectionPanel gameModeSelectionPanel;
    private DifficultySelectionPanel difficultyPanel;
    private GamePanel gamePanel;
    private SnakeGamePanel snakeGamePanel;
    private PongGamePanel pongGamePanel;
    private FlappyBirdPanel flappyBirdPanel;
    private BreakoutGamePanel breakoutGamePanel;
    private TwoZeroFourEightPanel twoZeroFourEightPanel;

    public TicTacToeGUI() {
        setTitle("Game Hub");
        setPreferredSize(new Dimension(800, 600)); // Set preferred size for the frame content
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainMenuPanel = new MainMenuPanel(this);
        gameModeSelectionPanel = new GameModeSelectionPanel(this);
        difficultyPanel = new DifficultySelectionPanel(this);
        gamePanel = new GamePanel(this);
        snakeGamePanel = new SnakeGamePanel(this);
        pongGamePanel = new PongGamePanel(this);
        flappyBirdPanel = new FlappyBirdPanel(this);
        breakoutGamePanel = new BreakoutGamePanel(this);
        twoZeroFourEightPanel = new TwoZeroFourEightPanel(this);

        mainPanel.add(mainMenuPanel, "MainMenu");
        mainPanel.add(gameModeSelectionPanel, "GameModeSelection");
        mainPanel.add(difficultyPanel, "DifficultySelection");
        mainPanel.add(gamePanel, "TicTacToeGame");
        mainPanel.add(snakeGamePanel, "SnakeGame");
        mainPanel.add(pongGamePanel, "PongGame");
        mainPanel.add(flappyBirdPanel, "FlappyBirdGame");
        mainPanel.add(breakoutGamePanel, "BreakoutGame");
        mainPanel.add(twoZeroFourEightPanel, "2048Game");

        add(mainPanel);
        showMainMenu();

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void showMainMenu() {
        cardLayout.show(mainPanel, "MainMenu");
    }

    public void showGameModeSelection() {
        cardLayout.show(mainPanel, "GameModeSelection");
    }

    public void showDifficultySelection() {
        cardLayout.show(mainPanel, "DifficultySelection");
    }

    public void setSinglePlayerMode(boolean singlePlayer) {
        gamePanel.setSinglePlayer(singlePlayer);
    }

    public void setDifficulty(GamePanel.Difficulty difficulty) {
        gamePanel.setDifficulty(difficulty);
    }

    public void showTicTacToeGame() {
        System.out.println("Switching to TicTacToeGame...");
        gamePanel.startNewGame();
        cardLayout.show(mainPanel, "TicTacToeGame");
        System.out.println("Switched to TicTacToeGame.");
    }

    public void showSnakeGame() {
        snakeGamePanel.startGame();
        cardLayout.show(mainPanel, "SnakeGame");
        snakeGamePanel.requestFocusInWindow();
    }

    public void showPongGame() {
        pongGamePanel.startGame();
        cardLayout.show(mainPanel, "PongGame");
        pongGamePanel.requestFocusInWindow();
    }

    public void showFlappyBirdGame() {
        flappyBirdPanel.startGame();
        cardLayout.show(mainPanel, "FlappyBirdGame");
        flappyBirdPanel.requestFocusInWindow();
    }

    public void showBreakoutGame() {
        breakoutGamePanel.startGame();
        cardLayout.show(mainPanel, "BreakoutGame");
        breakoutGamePanel.requestFocusInWindow();
    }

    public void showTwoZeroFourEightGame() {
        twoZeroFourEightPanel.startGame();
        cardLayout.show(mainPanel, "2048Game");
        twoZeroFourEightPanel.requestFocusInWindow();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TicTacToeGUI::new);
    }
}