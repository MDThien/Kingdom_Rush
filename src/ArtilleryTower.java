import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;
import core.TowerType;
import enemy.Enemy;
import image.ImageLoader;
import projectile.Projectile;
import projectile.CannonBall;

public class ArtilleryTower extends Tower {
    private final BufferedImage towerImage;
    private final List<Enemy> enemies;
    public ArtilleryTower(int x, int y, List<Enemy> enemies) {
        super(x, y, 60, 200, TowerType.ARTILLERY.getCost(), 2000);
        this.enemies = enemies;
        towerImage = ImageLoader.loadImage("png/tower/artillery_tower.png");
    }
    @Override public void draw(Graphics2D g2) { drawSprite(g2, towerImage, new Color(100,105,110)); }
    @Override public Projectile createProjectile(Enemy target) { return new CannonBall(x, y, target, damage, enemies); }
}
