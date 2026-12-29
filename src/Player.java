package model;

public class Player {

    // Attributes
    private int gold;
    private int lives;

    // Default constructor
    public Player() {
        this(265, 20);
    }

    // Parameterized constructor
    public Player(int gold, int lives) {

        if (gold < 0 || lives < 0) {
            throw new IllegalArgumentException(
                "Gold and lives cannot be negative"
            );
        }

        this.gold = gold;
        this.lives = lives;
    }

    // Getters
    public int getGold() {
        return gold;
    }

    public int getLives() {
        return lives;
    }

    // Add gold
    public void addGold(int amount) {
        if (amount > 0) {
            gold += amount;
        }
    }

    // Check if player has enough gold
    public boolean canAfford(int amount) {
        return amount > 0 && gold >= amount;
    }

    // Spend gold
    public boolean spendGold(int amount) {

        if (canAfford(amount)) {
            gold -= amount;
            return true;
        }

        return false;
    }

    // Reduce lives
    public void loseLife(int amount) {

        if (amount > 0) {
            lives = Math.max(0, lives - amount);
        }
    }

    // Check game over
    public boolean isGameOver() {
        return lives <= 0;
    }
}
