import java.awt.*;
import enemy.Enemy;
import enemy.DamageType;

public class Arrow extends Projectile {

    public Arrow(double x, double y, Enemy target, int damage) {
        
        super(x, y, target, damage, 480);
    }

    @Override
    public void draw(Graphics2D g2) {

        g2.setColor(new Color(100, 55, 20));

        // Draw arrow
        g2.setStroke(new BasicStroke(3));

        g2.drawLine(
            (int) x,
            (int) y,
            (int) x - 8,
            (int) y + 5
        );

        // Arrow head
        g2.setColor(Color.LIGHT_GRAY);

        g2.fillOval(
            (int) x - 3,
            (int) y - 3,
            6,
            6
        );
    }
}
