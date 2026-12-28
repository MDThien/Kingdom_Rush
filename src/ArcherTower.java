import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;
import core.TowerType;
import enemy.Enemy;
import image.ImageLoader;
import projectile.Projectile;
import projectile.Arrow;

public class ArcherTower extends Tower {
    private final BufferedImage towerImage;
    
    public ArcherTower(int x, int y) {
        super(x, y, 20, 150, TowerType.ARCHER.getCost(), 700);
        
        towerImage = ImageLoader.loadImage("png/tower/archer_tower.png");
    }
    @Override public void draw(Graphics2D g2) { drawSprite(g2, towerImage, new Color(77,130,65)); }
    @Override public Projectile createProjectile(Enemy target) { return new Arrow(x, y, target, damage); }
}
