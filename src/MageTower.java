import java.awt.*;
import java.awt.image.BufferedImage;

public class MageTower extends Tower {

    private BufferedImage towerImage;

    public MageTower(int x, int y) {

        super(x, y, 40, 180, 80, 1200);

        towerImage = ImageLoader.loadImage("png/towers/mage_tower.png");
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

        return new MagicOrb(x, y, target, damage);
    }
}

