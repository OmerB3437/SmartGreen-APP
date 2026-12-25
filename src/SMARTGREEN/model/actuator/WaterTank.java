package SMARTGREEN.model.actuator;

/**
 * Sulama sistemi için su deposunun kapasitesini ve su seviyesini yönetir.
 */
public class WaterTank {
    private final double capacity; // Maksimum kapasite (litre)
    private double currentLevel;   // Güncel su miktarı

    public WaterTank(double capacity, double initialLevel) {
        this.capacity = sanitizeNonNegative(capacity);
        this.currentLevel = clamp(initialLevel, 0.0, this.capacity);
    }

    public boolean isFull() {
        return currentLevel >= capacity;
    }

    public boolean isEmpty() {
        return currentLevel <= 0.0;
    }

    public boolean hasEnoughWater(double amount) {
        return isValidPositive(amount) && currentLevel >= amount;
    }

    // Suyu tüketir ve fiilen kullanılan miktarı döndürür
    public double consumeWater(double amount) {
        if (!isValidPositive(amount) || isEmpty()) {
            return 0.0;
        }
        double used = Math.min(currentLevel, amount);
        currentLevel -= used;
        return used;
    }

    public void refill() {
        this.currentLevel = this.capacity;
    }

    // Kapasiteyi aşmadan su ekler
    public void addWater(double amount) {
        if (!isValidPositive(amount)) {
            return;
        }
        this.currentLevel = Math.min(this.capacity, this.currentLevel + amount);
    }

    // Doluluk oranı (0.0 - 1.0)
    public double getFillRatio() {
        return capacity <= 0.0 ? 0.0 : currentLevel / capacity;
    }

    public double getCapacity() {
        return capacity;
    }

    public double getCurrentLevel() {
        return currentLevel;
    }

    private static double sanitizeNonNegative(double value) {
        if (!Double.isFinite(value) || value < 0.0) {
            return 0.0;
        }
        return value;
    }

    private static double clamp(double value, double min, double max) {
        double safeValue = sanitizeNonNegative(value);
        return Math.min(Math.max(min, safeValue), max);
    }

    private static boolean isValidPositive(double amount) {
        return Double.isFinite(amount) && amount > 0.0;
    }
}