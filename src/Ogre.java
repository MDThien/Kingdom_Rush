import java.awt.Color;
import java.awt.geom.Point2D;
import java.util.List;

public class Ogre extends Enemy {
    public Ogre(List<Point2D.Float> path) {
        super(220, 39, 0.1, 80, 2, path, new Color(140, 70, 70), "png/enemy/ogre.png", 56);
    }
}
