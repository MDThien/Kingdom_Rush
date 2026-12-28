import interfaces.Drawable;
import image.ImageLoader;
import java.awt.image.BufferedImage;
import interfaces.Updatable;
import java.awt.*;
import java.awt.geom.Point2D;
import java.util.List;
import java.util.Objects;

public abstract class Enemy implements Drawable, Updatable {
    private int hp;
    private final int maxHp;
    private final double speed; // pixels per second
    private final double armor;
    private final int goldReward;
    private final int lifeCost;
    private double x, y;
    private boolean reachedEnd;
    private final List<Point2D.Float> path;
    private int nextPointIndex = 1;
    private final Color color;
    private final BufferedImage enemyImage;
    private final int spriteHeight;

    protected Enemy(int hp, double speed, double armor, int goldReward,
                    int lifeCost, List<Point2D.Float> path, Color color,
                    String imagePath, int spriteHeight) {
        if (hp <= 0 || !Double.isFinite(speed) || speed <= 0 || armor < 0
                || armor >= 1 || goldReward < 0 || lifeCost <= 0) {
            throw new IllegalArgumentException("Invalid enemy stats");
        }
        if (path == null || path.size() < 2) {
            throw new IllegalArgumentException("Path needs at least two points");
        }
        this.hp = this.maxHp = hp;
        this.speed = speed;
        this.armor = armor;
        this.goldReward = goldReward;
        this.lifeCost = lifeCost;
        this.path = path.stream().map(q -> new Point2D.Float(q.x, q.y)).toList();
        this.color = Objects.requireNonNull(color);
        if (spriteHeight <= 0) throw new IllegalArgumentException("Invalid sprite height");
        this.spriteHeight = spriteHeight;
        this.enemyImage = ImageLoader.loadImage(imagePath);
        x = this.path.get(0).x;
        y = this.path.get(0).y;
    }

    @Override
    public void update(double deltaTime) { move(deltaTime); }

    // Consume the remaining movement budget across consecutive waypoints.
    public void move(double deltaTime) {
        if (!isAlive() || !Double.isFinite(deltaTime) || deltaTime <= 0) return;
        double remaining = speed * deltaTime;
        while (nextPointIndex < path.size()) {
            Point2D.Float target = path.get(nextPointIndex);
            double dx = target.x - x, dy = target.y - y;
            double distance = Math.hypot(dx, dy);
            if (distance <= remaining) {
                x = target.x;
                y = target.y;
                remaining -= distance;
                nextPointIndex++;
            } else {
                x += dx / distance * remaining;
                y += dy / distance * remaining;
                break;
            }
        }
        reachedEnd = nextPointIndex == path.size();
    }

    public void takeDamage(int damage) { takeDamage(damage, DamageType.PHYSICAL); }

    public void takeDamage(int damage, DamageType type) {
        if (damage <= 0 || !isAlive()) return;
        double reduction = Objects.requireNonNull(type) == DamageType.MAGIC ? 0 : armor;
        int effective = Math.max(1, (int) Math.round(damage * (1 - reduction)));
        hp = Math.max(0, hp - effective);
    }

    @Override
    public void draw(Graphics2D g) {
        if (!isAlive()) return;
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            int height = spriteHeight;
            int width = enemyImage == null ? height : Math.max(1,
                (int) Math.round((double) enemyImage.getWidth() / enemyImage.getHeight() * height));
            int dx = (int) Math.round(x - width / 2.0);
            int dy = (int) Math.round(y - height / 2.0);

            g2.setColor(new Color(0, 0, 0, 65));
            g2.fillOval(dx, dy + height - 8, width, 12);

            if (enemyImage != null) {
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.drawImage(enemyImage, dx, dy, width, height, null);
            } else {
                g2.setColor(color);
                g2.fillOval(dx, dy, width, height);
                g2.setColor(Color.BLACK);
                g2.drawOval(dx, dy, width, height);
            }

            int barX = (int) Math.round(x - 15);
            int barY = dy - 8;
            g2.setColor(Color.DARK_GRAY);
            g2.fillRect(barX, barY, 30, 4);
            g2.setColor(Color.GREEN);
            g2.fillRect(barX, barY, (int) Math.round(30.0 * hp / maxHp), 4);
        } finally { g2.dispose(); }
    }

    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getSpeed() { return speed; }
    public double getArmor() { return armor; }
    public int getGoldReward() { return goldReward; }
    public int getLifeCost() { return lifeCost; }
    public boolean isAlive() { return hp > 0 && !reachedEnd; }
    public boolean hasReachedEnd() { return reachedEnd; }
}
