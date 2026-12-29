package wave;
import java.util.List;
public record Wave(double interval, List<String> enemies) {
    public Wave {
        if (!Double.isFinite(interval) || interval <= 0 || enemies.isEmpty()) throw new IllegalArgumentException("Invalid wave");
        enemies = List.copyOf(enemies);
    }
}
