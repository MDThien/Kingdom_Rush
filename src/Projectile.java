import java.awt.*;

public abstract class Projectile {

    protected double x;
    protected double y;

    protected Enemy target;

    protected int damage;
    protected double speed;

    protected boolean hit;

    public Projectile(double x, double y, Enemy target, int damage, double speed) {

        this.x = x;
        this.y = y;
        this.target = target;
        this.damage = damage;
        this.speed = speed;

        this.hit = false;
    }

    // Move projectile toward target
    public boolean update() {
        
        if (hit || target == null || !target.isAlive()) {
            return true;
        }

        double dx = target.getX() - x;
        double dy = target.getY() - y;

        double distance = Math.sqrt(dx * dx + dy * dy);

        // Projectile reaches target
        if (distance <= speed || distance <= 10) {

            target.takeDamage(damage);
            hit = true;

            return true;
        }

        // Move projectile
        x += (dx / distance) * speed;
        y += (dy / distance) * speed;

        return false;
    }

    // Each projectile has its own appearance
    public abstract void draw(Graphics2D g2);
}
