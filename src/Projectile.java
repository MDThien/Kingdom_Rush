import interfaces.Drawable;
import enemy.Enemy;
import java.awt.Graphics2D;

public abstract class Projectile implements Drawable {
    protected double x, y;
    protected final Enemy target;
    protected final int damage;
    protected final double speed; // pixels per second
    protected boolean hit;

    public Projectile(double x, double y, Enemy target, int damage, double speed) {
        this.x = x; this.y = y;
        this.target = target; this.damage = damage; this.speed = speed;
    }
    // true means remove this projectile from the active list.
    public boolean update(double deltaTime) {
        if (hit || target == null || !target.isAlive()) return true;
        if (!Double.isFinite(deltaTime) || deltaTime <= 0) return false;
        double dx = target.getX() - x, dy = target.getY() - y;
        double distance = Math.hypot(dx, dy);
        double step = speed * deltaTime;
        if (distance <= step) {
            x = target.getX(); y = target.getY();
            onHit(); hit = true;
            return true;
        }
        x += dx / distance * step;
        y += dy / distance * step;
        return false;
    }
    protected void onHit() { target.takeDamage(damage); }
    public abstract void draw(Graphics2D g2);
}
