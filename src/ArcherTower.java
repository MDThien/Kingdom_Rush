import java.awt.*;
import java.awt.image.BufferedImage;

public class ArcherTower extends Tower {

    private BufferedImage towerImage;

    public ArcherTower(int x, int y) {
        
        super(x, y, 20, 150, 50, 700);

        towerImage = ImageLoader.loadImage("png/towers/archer_tower.png");
    }

    @Override
    public void draw(Graphics2D g2) {

        int width = 110;
        int height = 145;

        g2.drawImage(
            towerImage,
            x - width / 2,
            y - height,
            width,
            height,
            null
        );
    }

    @Override
    public Projectile createProjectile(Enemy target) {

        return new Arrow(x, y, target, damage);
    }
}
