
package enemy;

import java.awt.geom.Point2D;
import java.util.List;

public class Ogre extends Enemy {

    public Ogre(List<Point2D.Float> path) {

        super(
                220,
                39f,
                path,
                "ogre.png"
        );
    }
}
