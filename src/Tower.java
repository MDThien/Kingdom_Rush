import java.awt.*;
import java.util.List;

public abstract class Tower {

    protected int x;
    protected int y;

    protected int damage;
    protected double range;
    protected int cost;

    protected long fireRate;
    protected long lastShotTime;

    public Tower(int x, int y, int damage, double range, int cost, long fireRate) {

        this.x = x;
        this.y = y;
        this.damage = damage;
        this.range = range;
        this.cost = cost;
        this.fireRate = fireRate;

        this.lastShotTime = 0;
    }

    // Mỗi tower có 1 diện mạo riêng
    public abstract void draw(Graphics2D g2);

    // Tìm kẻ địch gần nhất
    public Enemy findTarget(List<Enemy> enemies) {

        Enemy target = null;
        double shortestDistance = range;

        for (Enemy enemy : enemies) {

            double dx = enemy.getX() - x;
            double dy = enemy.getY() - y;

            double distance = Math.sqrt(
                dx * dx + dy * dy
            );

            if (distance <= shortestDistance) {
                shortestDistance = distance;
                target = enemy;
            }
        }

        return target;
    }

    // Kiểm tra thời gian hồi chiêu khi bắn
    public boolean canShoot() {

        long currentTime = System.currentTimeMillis();

        if (currentTime - lastShotTime >= fireRate) {

            lastShotTime = currentTime;
            return true;
        }

        return false;
    }

    // Getters
    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getDamage() {
        return damage;
    }

    public double getRange() {
        return range;
    }

    public int getCost() {
        return cost;
    }

    // Tạo Projectile
    public abstract Projectile createProjectile(Enemy target);

    // Tạo phương thức tấn công
    public void attack(List<Enemy> enemies, List<Projectile> projectiles) {

        Enemy target = findTarget(enemies);

        if (target != null && canShoot()) {

        Projectile projectile = createProjectile(target);

        projectiles.add(projectile);
        }
    }
}

