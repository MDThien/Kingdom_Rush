package core;

import java.awt.Graphics2D;
import java.awt.Point;

import map.BuildSpot;
import model.Player;

public class EmptyGameSystems
        implements GameSystems {

    @Override
    public boolean tryBuild(
            TowerType type,
            BuildSpot spot) {

        return false;
    }

    @Override
    public void update(
            double deltaTime,
            Player player) {
    }

    @Override
    public void draw(Graphics2D g2) {
    }

    @Override
    public boolean startNextWave() {
        return false;
    }

    @Override
    public int getCurrentWave() {
        return 0;
    }

    @Override
    public int getTotalWaves() {
        return 7;
    }

    @Override
    public boolean allWavesCleared() {
        return false;
    }

    @Override
    public void reset(Point[] waypoints) {
    }
}
