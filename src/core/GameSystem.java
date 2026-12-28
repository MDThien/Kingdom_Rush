package core;

import java.awt.Graphics2D;
import java.awt.Point;

import map.BuildSpot;
import model.Player;

public interface GameSystems {

    boolean tryBuild(
        TowerType type,
        BuildSpot spot
    );

    void update(
        double deltaTime,
        Player player
    );

    void draw(Graphics2D g2);

    boolean startNextWave();

    int getCurrentWave();

    int getTotalWaves();

    boolean allWavesCleared();

    void reset(Point[] waypoints);

    default tower.Tower getTower(BuildSpot spot) { return null; }
    default boolean upgrade(BuildSpot spot, Player player) { return false; }
    default boolean sell(BuildSpot spot, Player player) { return false; }
    default boolean isWaveRunning() { return false; }
}
