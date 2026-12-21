package SMARTGREEN.model.actuator;

/**
 * Sulama sistemi için su deposu kapasitesini ve anlık su seviyesini yöneten model sınıfı.
 * Tüketim, dolum ve kapasite sınırlarını güvenli şekilde kontrol eder.
 */
public class WaterTank {
    private double capacity;      // Depo kapasitesi
    private double currentLevel;  // Depodaki mevcut su

    // Kapasite ve başlangıç seviyesini 0 ile kapasite aralığına sınırlandırarak depo oluşturur
    public WaterTank(double capacity, double initialLevel) {
        this.capacity = Math.max(0.0, capacity);
        this.currentLevel = Math.min(Math.max(0.0, initialLevel), this.capacity);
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
        return amount > 0 && currentLevel >= amount;
    }

    // İstenen miktar kadar suyu tüketir ve fiilen kullanılan miktarı döndürür
    public double consumeWater(double amount) {
        if (amount <= 0 || isEmpty()) {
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
        if (amount <= 0) {
            return;
        }
        this.currentLevel = Math.min(this.capacity, this.currentLevel + amount);
    }

    // Deponun maksimum kapasitesini döndürür
    public double getCapacity() {
        return capacity;
    }

    // Depodaki mevcut su miktarını döndürür
    public double getCurrentLevel() {
        return currentLevel;
    }
}