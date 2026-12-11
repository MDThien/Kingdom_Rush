

package enemy;

import interfaces.Drawable;
import interfaces.Updatable;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.geom.Point2D;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;

public abstract class Enemy implements Drawable, Updatable {

    private int hp;
    private final int maxHp;

    private float speed;
    private float x;
    private float y;

    private boolean blocked;
    private boolean reachedEnd;

    private List<Point2D.Float> path;
    private int nextPointIndex;

    private BufferedImage sprite;

    private static final int SPRITE_WIDTH = 48;
    private static final int SPRITE_HEIGHT = 48;

    private static final Map<String, BufferedImage> SPRITE_CACHE =
            new HashMap<>();

    public Enemy(int hp, float speed,
                 List<Point2D.Float> path,
                 String spriteName) {

        if (hp <= 0 || speed <= 0) {
            throw new IllegalArgumentException(
                    "Invalid enemy stats");
        }

        if (path == null || path.isEmpty()) {
            throw new IllegalArgumentException(
                    "Path cannot be empty");
        }

        this.hp = hp;
        this.maxHp = hp;
        this.speed = speed;

        this.path = new ArrayList<>();

        for (Point2D.Float point : path) {
            this.path.add(
                    new Point2D.Float(point.x, point.y));
        }

        this.x = this.path.get(0).x;
        this.y = this.path.get(0).y;

        this.nextPointIndex = 1;
        this.blocked = false;
        this.reachedEnd = this.path.size() == 1;

        this.sprite = loadSprite(spriteName);
    }

    // Load PNG image and reuse cached images
    private BufferedImage loadSprite(String fileName) {

        if (SPRITE_CACHE.containsKey(fileName)) {
            return SPRITE_CACHE.get(fileName);
        }

        File file = new File("assets/enemies", fileName);

        try {

            BufferedImage image = ImageIO.read(file);

            if (image == null) {
                System.err.println(
                        "Cannot read enemy image: " + fileName);
                return null;
            }

            SPRITE_CACHE.put(fileName, image);

            return image;

        } catch (IOException e) {

            System.err.println(
                    "Cannot load enemy image: " + fileName);

            return null;
        }
    }

    @Override
    public void update() {
        update(1.0f / 60.0f);
    }

    // Update using actual elapsed time
    public void update(float deltaTime) {

        if (deltaTime <= 0 || blocked ||
                hp <= 0 || reachedEnd) {
            return;
        }

        moveBy(speed * deltaTime);
    }

    // Move enemy along the path
    public void move() {
        moveBy(speed / 60.0f);
    }

    private void moveBy(float distance) {

        if (blocked || hp <= 0 || reachedEnd) {
            return;
        }

        float remaining = distance;

        while (remaining > 0 && !reachedEnd) {

            Point2D.Float target = path.get(nextPointIndex);

            float dx = target.x - x;
            float dy = target.y - y;

            float distanceToTarget =
                    (float) Math.sqrt(dx * dx + dy * dy);

            if (distanceToTarget <= remaining ||
                    distanceToTarget < 0.001f) {

                x = target.x;
                y = target.y;

                remaining -= distanceToTarget;

                nextPointIndex++;

                if (nextPointIndex >= path.size()) {
                    reachedEnd = true;
                }

            } else {

                x += (dx / distanceToTarget) * remaining;
                y += (dy / distanceToTarget) * remaining;

                remaining = 0;
            }
        }
    }

    // Receive damage from towers
    public void takeDamage(int damage) {

        if (damage <= 0 || hp <= 0) {
            return;
        }

        hp -= damage;

        if (hp < 0) {
            hp = 0;
        }
    }

    // Draw PNG sprite and health bar
    @Override
    public void draw(Graphics2D g) {

        if (hp <= 0) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();

        try {

            int drawX = Math.round(x - SPRITE_WIDTH / 2f);
            int drawY = Math.round(y - SPRITE_HEIGHT / 2f);

            // Draw PNG image
            if (sprite != null) {

                g2.drawImage(
                        sprite,
                        drawX,
                        drawY,
                        SPRITE_WIDTH,
                        SPRITE_HEIGHT,
                        null
                );

            } else {

                // Fallback if PNG is missing
                g2.setColor(Color.GRAY);

                g2.fillOval(
                        drawX,
                        drawY,
                        SPRITE_WIDTH,
                        SPRITE_HEIGHT
                );
            }

            // Draw health bar
            int barWidth = 40;
            int barHeight = 5;

            g2.setColor(Color.DARK_GRAY);

            g2.fillRect(
                    drawX + 4,
                    drawY - 8,
                    barWidth,
                    barHeight
            );

            g2.setColor(Color.GREEN);

            int healthWidth =
                    (int) ((float) hp / maxHp * barWidth);

            g2.fillRect(
                    drawX + 4,
                    drawY - 8,
                    healthWidth,
                    barHeight
            );

        } finally {
            g2.dispose();
        }
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getSpeed() {
        return speed;
    }

    public boolean isAlive() {
        return hp > 0;
    }

    public boolean isBlocked() {
        return blocked;
    }

    public void setBlocked(boolean blocked) {
        this.blocked = blocked;
    }

    public boolean hasReachedEnd() {
        return reachedEnd;
    }
}

