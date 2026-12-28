import java.awt.Color;
import java.awt.geom.Point2D;
import java.util.List;

public class Goblin extends Enemy {
    public Goblin(List<Point2D.Float> path) {
        super(50, 108, 0, 10, 1, path, new Color(70, 170, 70), "png/enemy/goblin.png", 32);
    }
}
