package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;

/**
 * Sera içindeki hava sirkülasyonunu artırmaktan sorumlu havalandırma aktüatörü sınıfı.
 * Açık durumdayken tanımlanan havalandırma hızı kadar ortam havalandırma seviyesini yükseltir.
 */
public class VentilationSystem extends Actuator {
    // Tek etki uygulamasında havalandırma seviyesine eklenecek değer
    private double ventilationRate;

    // Kimlik, başlangıç durumu ve havalandırma hızı ile havalandırma sistemi oluşturur; hızı negatif olamaz
    public VentilationSystem(String id, boolean isOn, double ventilationRate) {
        super(id, isOn);
        this.ventilationRate = Math.max(0.0, ventilationRate);
    }

    // Sistem açıksa sera havalandırma seviyesini havalandırma hızı kadar artırır
    @Override
    public void applyEffect(Greenhouse greenhouse) {
        if (greenhouse == null) {
            return;
        }

        if (isOn()) {
            greenhouse.ventilationLevel += ventilationRate;
        }
    }

    // Güncel havalandırma hızını döndürür
    public double getVentilationRate() {
        return ventilationRate;
    }

    // Havalandırma hızını negatif olmayacak şekilde günceller
    public void setVentilationRate(double ventilationRate) {
        this.ventilationRate = Math.max(0.0, ventilationRate);
    }
}