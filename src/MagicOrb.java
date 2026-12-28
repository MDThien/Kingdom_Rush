import java.awt.*;
import enemy.Enemy;
import enemy.DamageType;

public class MagicOrb extends Projectile {

    public MagicOrb(double x, double y, Enemy target, int damage) {

        super(x, y, target, damage, 240);
    }

    @Override
    protected void onHit() { target.takeDamage(damage, DamageType.MAGIC); }

    @Override
    public void draw(Graphics2D g2) {

        // Outer glow (Ánh sáng bên ngoài)
        g2.setColor(new Color(160, 50, 255, 80));

        // Vẽ hình oval được tô màu
        g2.fillOval((int) x - 12, (int) y - 12, 24, 24);

        // Magic orb
        g2.setColor(new Color(170, 50, 255));

        g2.fillOval((int) x - 7, (int) y - 7, 14, 14);

        // Inner light (Ánh sáng bên trong)
        g2.setColor(Color.WHITE);

        g2.fillOval((int) x - 3, (int) y - 3, 6, 6);
    }
}
