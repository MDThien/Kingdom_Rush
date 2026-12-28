package core;

import java.awt.Graphics2D;

import model.Player;
import map.GameMap;
import map.BuildSpot;

public class GameManager {

    private Player player;
    private final GameMap gameMap;
    private GameState state;

    private final GameSystems systems;

    // Default constructor
    public GameManager() {
        this(new TeamGameSystems());
    }

    // Dependency Injection
    public GameManager(GameSystems systems) {

        this.systems = java.util.Objects.requireNonNull(systems);

        player = new Player();
        gameMap = new GameMap();
        state = GameState.MENU;

        systems.reset(gameMap.getWaypoints());
    }

    public Player getPlayer() {
        return player;
    }

    public GameMap getGameMap() {
        return gameMap;
    }

    public GameState getState() {
        return state;
    }

    public int getCurrentWave() {
        return systems.getCurrentWave();
    }

    public int getTotalWaves() {
        return systems.getTotalWaves();
    }

    // =============================
    // STATE MANAGEMENT
    // =============================

    public void startGame() {

        if (state == GameState.MENU) {
            state = GameState.PLAYING;
        }
    }

    public void pauseGame() {

        if (state == GameState.PLAYING) {
            state = GameState.PAUSED;
        }
    }

    public void resumeGame() {

        if (state == GameState.PAUSED) {
            state = GameState.PLAYING;
        }
    }

    public void restartGame() {

        resetGame();

        state = GameState.PLAYING;
    }

    public void returnToMenu() {

        resetGame();

        state = GameState.MENU;
    }

    private void resetGame() {

        player = new Player();

        systems.reset(gameMap.getWaypoints());
    }

    // =============================
    // BUILD TOWER
    // =============================

    public boolean buildTower(
            TowerType type,
            BuildSpot spot) {

        if (state != GameState.PLAYING) {
            return false;
        }

        if (type == null || spot == null) {
            return false;
        }

        // Check whether the spot belongs to the map
        if (gameMap.findBuildSpot(
                spot.getX(), spot.getY()) != spot) {

            return false;
        }

        int cost = type.getCost();

        // Check player gold
        if (!player.canAfford(cost)) {
            return false;
        }

        // Ask Tower System to build the tower
        if (!systems.tryBuild(type, spot)) {
            return false;
        }

        // Spend gold only after successful construction
        return player.spendGold(cost);
    }

    // =============================
    // WAVE SYSTEM
    // =============================

    public tower.Tower getTower(BuildSpot spot) { return systems.getTower(spot); }

    public boolean upgradeTower(BuildSpot spot) {
        return state == GameState.PLAYING && systems.upgrade(spot, player);
    }

    public boolean sellTower(BuildSpot spot) {
        return state == GameState.PLAYING && systems.sell(spot, player);
    }

    public boolean isWaveRunning() { return systems.isWaveRunning(); }

    public boolean startNextWave() {

        if (state != GameState.PLAYING) {
            return false;
        }

        return systems.startNextWave();
    }

    // =============================
    // UPDATE GAME
    // =============================

    public void update(double deltaTime) {

        if (state != GameState.PLAYING) {
            return;
        }

        if (player.isGameOver()) {

            state = GameState.LOSE;
            return;
        }

        // Update Tower, Enemy and Wave systems
        systems.update(deltaTime, player);

        // Check defeat after gameplay update
        if (player.isGameOver()) {

            state = GameState.LOSE;

        } else if (systems.allWavesCleared()) {

            state = GameState.WIN;
        }
    }

    // =============================
    // DRAW GAME OBJECTS
    // =============================

    public void drawSystems(Graphics2D g2) {

        Graphics2D copy =
            (Graphics2D) g2.create();

        try {
            systems.draw(copy);
        } finally {
            copy.dispose();
        }
    }
}
