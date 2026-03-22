package project1;

import java.awt.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

public class ParticleSystem {
    private ArrayList<Particle> particles;
    private Random random;
    private int width;
    private int height;

    public ParticleSystem(int width, int height) {
        this.width = width;
        this.height = height;
        this.particles = new ArrayList<>();
        this.random = new Random();
    }

    public void update() {
        // Add new particles occasionally
        if (particles.size() < 100) {
            particles.add(new Particle(random.nextInt(width), height, random));
        }

        Iterator<Particle> iterator = particles.iterator();
        while (iterator.hasNext()) {
            Particle p = iterator.next();
            p.update();
            if (!p.isAlive(width, height)) {
                iterator.remove();
            }
        }
    }

    public void draw(Graphics2D g2d) {
        for (Particle p : particles) {
            p.draw(g2d);
        }
    }

    private class Particle {
        double x, y;
        double vx, vy;
        float alpha;
        float size;
        Color color;

        public Particle(int startX, int startY, Random rand) {
            x = startX;
            y = startY;
            vx = (rand.nextDouble() - 0.5) * 2; // -1 to 1
            vy = -rand.nextDouble() * 3 - 1; // Upward movement
            alpha = 1.0f;
            size = rand.nextFloat() * 5 + 2;

            // Random colors consistent with the theme
            if (rand.nextBoolean()) {
                color = new Color(255, 255, 255); // White
            } else {
                color = new Color(253, 116, 108); // Accent color
            }
        }

        public void update() {
            x += vx;
            y += vy;
            alpha -= 0.005; // Fade out
            if (alpha < 0)
                alpha = 0;
        }

        public boolean isAlive(int w, int h) {
            return alpha > 0 && x >= 0 && x <= w && y >= 0 && y <= h;
        }

        public void draw(Graphics2D g2d) {
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2d.setColor(color);
            g2d.fillOval((int) x, (int) y, (int) size, (int) size);
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f)); // Reset
        }
    }
}
