import java.awt.Color;
import java.awt.geom.Point2D;
import java.util.List;

public class Orc extends Enemy {
    public Orc(List<Point2D.Float> path) {
        super(100, 66, 0.3, 25, 1, path, new Color(180, 100, 50), "png/enemy/orc.png", 42);
    }
}
