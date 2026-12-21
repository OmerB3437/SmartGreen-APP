package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;

/**
 * Sera içindeki aydınlatma seviyesini artırmaktan sorumlu aktüatör sınıfı.
 * Açık durumdayken tanımlanan ışık hızı kadar ortam ışık değerini yükseltir.
 */
public class LightingSystem extends Actuator {
    // Tek etki uygulamasında ışık seviyesine eklenecek değer
    private double lightRate;

    // Kimlik, başlangıç durumu ve ışık hızı ile aydınlatma sistemi oluşturur; hızı negatif olamaz
    public LightingSystem(String id, boolean isOn, double lightRate) {
        super(id, isOn);
        this.lightRate = Math.max(0.0, lightRate);
    }

    // Sistem açıksa sera ışık seviyesini aydınlatma hızı kadar artırır
    @Override
    public void applyEffect(Greenhouse greenhouse) {
        if (greenhouse == null) {
            return;
        }
        if (isOn()) {
            greenhouse.lightLevel += lightRate;
        }
    }

    // Güncel aydınlatma hızını döndürür
    public double getLightRate() {
        return lightRate;
    }

    // Aydınlatma hızını negatif olmayacak şekilde günceller
    public void setLightRate(double lightRate) {
        this.lightRate = Math.max(0.0, lightRate);
    }
}