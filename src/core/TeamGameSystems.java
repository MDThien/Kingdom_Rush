package core;

import java.awt.Graphics2D;
import java.awt.Point;
import manager.*;
import map.BuildSpot;
import model.Player;
import tower.Tower;

public class TeamGameSystems implements GameSystems {
    private final EnemyManager enemies = new EnemyManager();
    private final TowerManager towers = new TowerManager(enemies.getEnemies());
    private final WaveManager waves = new WaveManager();
    @Override public boolean tryBuild(TowerType type, BuildSpot spot) { return towers.tryBuild(type, spot); }
    @Override public Tower getTower(BuildSpot spot) { return towers.getTower(spot); }
    @Override public boolean upgrade(BuildSpot spot, Player player) { return towers.upgrade(spot, player); }
    @Override public boolean sell(BuildSpot spot, Player player) { return towers.sell(spot, player); }
    @Override public void update(double deltaTime, Player player) {
        if (!Double.isFinite(deltaTime) || deltaTime <= 0) return;
        waves.update(deltaTime, enemies);
        enemies.update(deltaTime);
        enemies.settle(player); // exited enemies cannot be targeted
        if (player.isGameOver()) return;
        towers.update(deltaTime);
        enemies.settle(player); // reward each removed enemy exactly once
        waves.finishIfClear(enemies, player);
    }
    @Override public void draw(Graphics2D g) { enemies.draw(g); towers.draw(g); }
    @Override public boolean startNextWave() { return waves.startNextWave(); }
    @Override public int getCurrentWave() { return waves.getCurrentWave(); }
    @Override public int getTotalWaves() { return waves.getTotalWaves(); }
    @Override public boolean isWaveRunning() { return waves.isRunning(); }
    @Override public boolean allWavesCleared() { return waves.allWavesCleared(); }
    @Override public void reset(Point[] waypoints) { towers.reset(); enemies.reset(waypoints); waves.reset(); }
}
