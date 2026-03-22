package project1;

import java.io.*;
import java.util.Properties;

public class HighScoreManager {
    private static final String FILE_NAME = "highscores.properties";
    private static Properties properties = new Properties();

    static {
        loadScores();
    }

    private static void loadScores() {
        try (InputStream input = new FileInputStream(FILE_NAME)) {
            properties.load(input);
        } catch (IOException ex) {
            // File might not exist yet, ignore
        }
    }

    private static void saveScores() {
        try (OutputStream output = new FileOutputStream(FILE_NAME)) {
            properties.store(output, "Game High Scores");
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    public static int getHighScore(String game) {
        String score = properties.getProperty(game, "0");
        return Integer.parseInt(score);
    }

    public static void setHighScore(String game, int score) {
        int currentHigh = getHighScore(game);
        if (score > currentHigh) {
            properties.setProperty(game, String.valueOf(score));
            saveScores();
        }
    }
}
