import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;
import core.TowerType;
import enemy.Enemy;
import image.ImageLoader;
import projectile.Projectile;
import projectile.MagicOrb;

public class MageTower extends Tower {
    private final BufferedImage towerImage;
    
    public MageTower(int x, int y) {
        super(x, y, 40, 180, TowerType.MAGE.getCost(), 1200);
        
        towerImage = ImageLoader.loadImage("png/tower/mage_tower.png");
    }
    @Override public void draw(Graphics2D g2) { drawSprite(g2, towerImage, new Color(130,85,190)); }
    @Override public Projectile createProjectile(Enemy target) { return new MagicOrb(x, y, target, damage); }
}
