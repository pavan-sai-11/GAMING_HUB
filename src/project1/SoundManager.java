package project1;

import javax.sound.sampled.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SoundManager {

    private static final ExecutorService soundExecutor = Executors.newCachedThreadPool();

    public static void playSound(String type) {
        soundExecutor.submit(() -> {
            try {
                switch (type) {
                    case "click":
                        generateTone(400, 50, 0.5); // Short beep
                        break;
                    case "jump":
                        generateTone(600, 100, 0.5); // Jump sound
                        break;
                    case "score":
                        generateTone(1000, 100, 0.5); // high pitch score
                        break;
                    case "gameover":
                        generateTone(200, 300, 0.5); // Low pitch fail
                        break;
                    case "hit":
                        generateTone(150, 100, 0.5); // Thud
                        break;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private static void generateTone(int hz, int msecs, double vol) throws LineUnavailableException {
        float SAMPLE_RATE = 8000f;
        byte[] buf = new byte[1];
        AudioFormat af = new AudioFormat(SAMPLE_RATE, 8, 1, true, false);
        SourceDataLine sdl = AudioSystem.getSourceDataLine(af);
        sdl.open(af);
        sdl.start();
        for (int i = 0; i < msecs * 8; i++) {
            double angle = i / (SAMPLE_RATE / hz) * 2.0 * Math.PI;
            buf[0] = (byte) (Math.sin(angle) * 127.0 * vol);
            sdl.write(buf, 0, 1);
        }
        sdl.drain();
        sdl.stop();
        sdl.close();
    }
}
