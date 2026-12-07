import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;

public class ArtilleryTower extends Tower {

    private BufferedImage towerImage;

    private List<Enemy> enemies;

    public ArtilleryTower(
        int x, int y, List<Enemy> enemies
    ) {

        super(x, y, 60, 200, 120, 2000);

        this.enemies = enemies;

        towerImage = ImageLoader.loadImage("png/towers/artillery_tower.png");
    }

    @Override
    public void draw(Graphics2D g2) {

        int width = 120;
        int height = 140;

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

        return new CannonBall(
            x, y, target, damage, enemies
        );
    }
}
