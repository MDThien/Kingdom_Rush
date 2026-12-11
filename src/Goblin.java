
package enemy;

import java.awt.geom.Point2D;
import java.util.List;

public class Goblin extends Enemy {

    public Goblin(List<Point2D.Float> path) {

        super(
                50,
                108f,
                path,
                "goblin.png"
        );
    }
}
