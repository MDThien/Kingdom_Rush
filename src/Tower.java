import java.awt.*;
import java.util.List;
import enemy.Enemy;
import projectile.Projectile;
import interfaces.Drawable;
import java.awt.image.BufferedImage;

public abstract class Tower implements Drawable {
    protected final int x, y;
    protected int damage;
    protected double range;
    protected final int cost;
    protected final long fireRate; // milliseconds, converted to seconds
    private double cooldown;
    private int level = 1;
    private int invested;

    public Tower(int x, int y, int damage, double range, int cost, long fireRate) {
        this.x = x; this.y = y; this.damage = damage;
        this.range = range; this.cost = cost; this.fireRate = fireRate;
        invested = cost;
    }
    public abstract void draw(Graphics2D g2);
    public abstract Projectile createProjectile(Enemy target);

    // Linear search, selecting the nearest active enemy in range.
    public Enemy findTarget(List<Enemy> enemies) {
        Enemy target = null;
        double best = range * range;
        for (Enemy enemy : enemies) {
            if (!enemy.isAlive()) continue;
            double dx = enemy.getX() - x, dy = enemy.getY() - y;
            double distance2 = dx * dx + dy * dy;
            if (distance2 <= best) { best = distance2; target = enemy; }
        }
        return target;
    }
    public void attack(double deltaTime, List<Enemy> enemies, List<Projectile> projectiles) {
        cooldown = Math.max(0, cooldown - deltaTime);
        if (cooldown > 1e-9) return;
        Enemy target = findTarget(enemies);
        if (target != null) {
            projectiles.add(createProjectile(target));
            cooldown = fireRate / 1000.0;
        }
    }
    public int getX() { return x; }
    public int getY() { return y; }
    public int getDamage() { return damage; }
    public double getRange() { return range; }
    public int getCost() { return cost; }
    public int getLevel() { return level; }
    public boolean canUpgrade() { return level < 3; }
    public int getUpgradeCost() { return (int)Math.ceil(cost * (level == 1 ? .75 : 1.0)); }
    public int getSellValue() { return invested * 7 / 10; }
    public boolean upgrade() {
        if (!canUpgrade()) return false;
        invested += getUpgradeCost();
        level++;
        damage = (int)Math.ceil(damage * 1.4);
        range += 10;
        return true;
    }
    // Sprite fallback keeps gameplay working even when assets are missing.
    protected void drawSprite(Graphics2D g, BufferedImage image, Color fallback) {
        int height = 80;
        if (image != null) {
            int width = (int)Math.round(height * (double)image.getWidth() / image.getHeight());
            g.drawImage(image, x - width/2, y - height + 10, width, height, null);
        } else {
            g.setColor(new Color(110,110,100));
            g.fillRoundRect(x-19,y-43,38,52,6,6);
            g.setColor(fallback);
            g.fillPolygon(new int[]{x-25,x,x+25},new int[]{y-40,y-65,y-40},3);
        }
        g.setColor(new Color(35,35,30,220));
        g.fillRoundRect(x-13,y+10,26,16,5,5);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 11));
        g.drawString("L" + level,x-7,y+22);
    }
}
