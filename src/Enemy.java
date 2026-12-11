
package enemy;

import interfaces.Drawable;
import interfaces.Updatable;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.util.List;

public abstract class Enemy implements Drawable, Updatable {

    private int hp;
    private final int maxHp;
    private float speed;

    private float x;
    private float y;

    private boolean blocked;
    private boolean reachedEnd;

    private final List<Point2D.Float> path;
    private int nextPointIndex;

    private final Color color;

    public Enemy(int hp, float speed,
                 List<Point2D.Float> path, Color color) {

        if (hp <= 0 || speed <= 0) {
            throw new IllegalArgumentException("Invalid enemy stats");
        }

        if (path == null || path.isEmpty()) {
            throw new IllegalArgumentException("Path cannot be empty");
        }

        this.hp = hp;
        this.maxHp = hp;
        this.speed = speed;
        this.path = List.copyOf(path);
        this.color = color;

        this.x = path.get(0).x;
        this.y = path.get(0).y;

        this.nextPointIndex = 1;
        this.blocked = false;
        this.reachedEnd = path.size() == 1;
    }

    @Override
    public void update() {
        move();
    }

    public void move() {

        if (blocked || hp <= 0 || reachedEnd) {
            return;
        }

        Point2D.Float target = path.get(nextPointIndex);

        float dx = target.x - x;
        float dy = target.y - y;

        float distance = (float) Math.sqrt(dx * dx + dy * dy);

        if (distance <= speed || distance == 0) {

            x = target.x;
            y = target.y;

            nextPointIndex++;

            if (nextPointIndex >= path.size()) {
                reachedEnd = true;
            }

        } else {

            x += (dx / distance) * speed;
            y += (dy / distance) * speed;
        }
    }

    public void takeDamage(int damage) {

        if (damage <= 0 || hp <= 0) {
            return;
        }

        hp -= damage;

        if (hp < 0) {
            hp = 0;
        }
    }

    @Override
    public void draw(Graphics2D g) {

        if (hp <= 0) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();

        try {
            int size = 24;

            int drawX = Math.round(x - size / 2f);
            int drawY = Math.round(y - size / 2f);

            // Draw enemy body
            g2.setColor(color);
            g2.fillOval(drawX, drawY, size, size);

            // Draw enemy border
            g2.setColor(Color.BLACK);
            g2.drawOval(drawX, drawY, size, size);

            // Draw health bar
            int barWidth = 30;
            int barHeight = 4;

            g2.setColor(Color.DARK_GRAY);
            g2.fillRect(drawX - 3, drawY - 8,
                        barWidth, barHeight);

            g2.setColor(Color.GREEN);
            int healthWidth =
                Math.round((float) hp / maxHp * barWidth);

            g2.fillRect(drawX - 3, drawY - 8,
                        healthWidth, barHeight);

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
