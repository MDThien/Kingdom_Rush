package core;

public enum TowerType {

    ARCHER(70),
    MAGE(100),
    ARTILLERY(125);

    private final int cost;

    TowerType(int cost) {
        this.cost = cost;
    }

    public int getCost() {
        return cost;
    }
}
