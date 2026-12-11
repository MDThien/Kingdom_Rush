
package enemy;

import java.awt.geom.Point2D;
import java.util.List;
import java.util.Locale;

public class EnemyFactory {

    public static Enemy createEnemy(
            String type, List<Point2D.Float> path) {

        if (type == null) {
            throw new IllegalArgumentException(
                "Enemy type cannot be null"
            );
        }

        switch (type.trim().toUpperCase(Locale.ROOT)) {

            case "GOBLIN":
                return new Goblin(path);

            case "ORC":
                return new Orc(path);

            case "OGRE":
                return new Ogre(path);

            default:
                throw new IllegalArgumentException(
                    "Unknown enemy type: " + type
                );
        }
    }
}
