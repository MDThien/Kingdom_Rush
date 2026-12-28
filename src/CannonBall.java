import java.awt.*;
import enemy.Enemy;
import enemy.DamageType;
import java.util.List;

public class CannonBall extends Projectile {

    private List<Enemy> enemies;

    private double explosionRadius;

    public CannonBall(double x, double y,
                      Enemy target, int damage,
                      List<Enemy> enemies) {

        super(x, y, target, damage, 300);

        this.enemies = enemies;
        this.explosionRadius = 55;
    }

    // Explosion damage
    @Override
    protected void onHit() {

        double impactX = x;
        double impactY = y;

        for (Enemy enemy : enemies) {

            if (!enemy.isAlive()) {
                continue;
            }

            double dx = enemy.getX() - impactX;
            double dy = enemy.getY() - impactY;

            double distance = Math.sqrt(
                dx * dx + dy * dy
            );

            if (distance <= explosionRadius) {

                enemy.takeDamage(damage, DamageType.EXPLOSIVE);
            }
        }
    }

    // Draw cannonball
    @Override
    public void draw(Graphics2D g2) {

        // Outer glow
        g2.setColor(new Color(255, 120, 30, 70));

        g2.fillOval(
            (int) x - 12,
            (int) y - 12,
            24,
            24
        );

        // Cannonball
        g2.setColor(Color.DARK_GRAY);

        g2.fillOval(
            (int) x - 7,
            (int) y - 7,
            14,
            14
        );

        // Highlight
        g2.setColor(Color.LIGHT_GRAY);

        g2.fillOval(
            (int) x - 3,
            (int) y - 4,
            5,
            5
        );
    }
}
