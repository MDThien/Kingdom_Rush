
package enemy;

import java.awt.geom.Point2D;
import java.util.List;

public class Orc extends Enemy {

    public Orc(List<Point2D.Float> path) {

        super(
                100,
                66f,
                path,
                "orc.png"
        );
    }
}
