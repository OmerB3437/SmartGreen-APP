package SMARTGREEN.model.actuator;

public class WaterTank {
    private double capacity;      // Depo kapasitesi
    private double currentLevel;  // Depodaki mevcut su

    public WaterTank(double capacity, double initialLevel) {
        this.capacity = Math.max(0.0, capacity);
        this.currentLevel = Math.min(Math.max(0.0, initialLevel), this.capacity);
    }

    public boolean isFull() {
        return currentLevel >= capacity;
    }

    public boolean isEmpty() {
        return currentLevel <= 0.0;
    }

    public boolean hasEnoughWater(double amount) {
        return amount > 0 && currentLevel >= amount;
    }

    public double consumeWater(double amount) {
        if (amount <= 0 || isEmpty()) {
            return 0.0;
        }
        double used = Math.min(currentLevel, amount);
        currentLevel -= used;
        return used;
    }

    public void refill() {
        this.currentLevel = this.capacity;
    }

    public void addWater(double amount) {
        if (amount <= 0) {
            return;
        }
        this.currentLevel = Math.min(this.capacity, this.currentLevel + amount);
    }

    public double getCapacity() {
        return capacity;
    }

    public double getCurrentLevel() {
        return currentLevel;
    }
}