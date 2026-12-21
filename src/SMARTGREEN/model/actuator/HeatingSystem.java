package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;

/**
 * Sera sıcaklığını artırmaktan sorumlu ısıtma aktüatörü sınıfı.
 * Açık durumdayken tanımlanan ısıtma hızı kadar sıcaklığı yükseltir.
 */
public class HeatingSystem extends Actuator {
    // Tek etki uygulamasında sıcaklığa eklenecek değer (°C)
    private double heatingRate;

    // Kimlik, başlangıç durumu ve ısıtma hızı ile ısıtma sistemi oluşturur; hızı negatif olamaz
    public HeatingSystem(String id, boolean isOn, double heatingRate) {
        super(id, isOn);
        this.heatingRate = Math.max(0.0, heatingRate);
    }

    // Sistem açıksa ve ısıtma hızı pozitifse sera sıcaklığını artırır
    @Override
    public void applyEffect(Greenhouse greenhouse) {
        if (greenhouse == null) {
            return;
        }
        if (isOn() && heatingRate > 0) {
            greenhouse.temperature += heatingRate;
        }
    }

    // Güncel ısıtma hızını döndürür
    public double getHeatingRate() {
        return heatingRate;
    }

    // Isıtma hızını negatif olmayacak şekilde günceller
    public void setHeatingRate(double heatingRate) {
        this.heatingRate = Math.max(0.0, heatingRate);
    }
}