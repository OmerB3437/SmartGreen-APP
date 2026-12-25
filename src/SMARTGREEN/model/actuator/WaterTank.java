package SMARTGREEN.model.actuator;

/**
 * Sulama sistemi için su deposu kapasitesini ve anlık su seviyesini yöneten model sınıfı.
 * Tüketim, dolum ve kapasite sınırlarını güvenli şekilde kontrol eder.
 */
public class WaterTank {
    private final double capacity; // Depo maksimum kapasitesi (litre / birim)
    private double currentLevel; // Depodaki güncel kullanılabilir su miktarı

    // Kapasite ve başlangıç seviyesini 0 ile kapasite aralığına sınırlandırarak depo oluşturur
    public WaterTank(double capacity, double initialLevel) {
        this.capacity = sanitizeNonNegative(capacity);
        this.currentLevel = clamp(initialLevel, 0.0, this.capacity);
    }

    // Deponun tam dolu olup olmadığını döndürür
    public boolean isFull() {
        return currentLevel >= capacity;
    }

    // Depoda kullanılabilir su kalıp kalmadığını döndürür
    public boolean isEmpty() {
        return currentLevel <= 0.0;
    }

    // İstenen miktar için yeterli su bulunup bulunmadığını kontrol eder
    public boolean hasEnoughWater(double amount) {
        return isValidPositive(amount) && currentLevel >= amount;
    }

    // İstenen miktar kadar suyu tüketir ve fiilen kullanılan miktarı döndürür
    public double consumeWater(double amount) {
        if (!isValidPositive(amount) || isEmpty()) {
            return 0.0;
        }
        double used = Math.min(currentLevel, amount);
        currentLevel -= used;
        return used;
    }

    // Depoyu tam kapasiteye doldurur
    public void refill() {
        this.currentLevel = this.capacity;
    }

    // Pozitif miktarda suyu kapasiteyi aşmayacak şekilde depoya ekler
    public void addWater(double amount) {
        if (!isValidPositive(amount)) {
            return;
        }
        this.currentLevel = Math.min(this.capacity, this.currentLevel + amount);
    }

    // Doluluk oranını 0.0 - 1.0 aralığında döndürür (kapasite 0 ise 0.0)
    public double getFillRatio() {
        return capacity <= 0.0 ? 0.0 : currentLevel / capacity;
    }

    // Deponun maksimum kapasitesini döndürür
    public double getCapacity() {
        return capacity;
    }

    // Depodaki mevcut su miktarını döndürür
    public double getCurrentLevel() {
        return currentLevel;
    }

    // Negatif veya geçersiz (NaN/Sonsuz) kapasite değerlerini 0.0'a çeker
    private static double sanitizeNonNegative(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value < 0.0) {
            return 0.0;
        }
        return value;
    }

    // Değeri [min, max] aralığına sınırlar
    private static double clamp(double value, double min, double max) {
        double safeValue = sanitizeNonNegative(value);
        return Math.min(Math.max(min, safeValue), max);
    }

    // Tüketim ve ekleme işlemlerinde pozitif ve sonlu miktar kontrolü yapar
    private static boolean isValidPositive(double amount) {
        return !Double.isNaN(amount) && !Double.isInfinite(amount) && amount > 0.0;
    }
}