package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;

/**
 * Sera sıcaklığını düşürmekten sorumlu soğutma aktüatörü sınıfı.
 * Açık durumdayken tanımlanan soğutma hızı kadar sıcaklığı azaltır.
 */
public class CoolingSystem extends Actuator {
    // Tek etki uygulamasında sıcaklıktan düşürülecek değer (°C)
    private double coolingRate;

    // Kimlik, başlangıç durumu ve soğutma hızı ile soğutma sistemi oluşturur
    public CoolingSystem(String id, boolean isOn, double coolingRate) {
        super(id, isOn);
        this.coolingRate = coolingRate;
    }

    // Soğutucuyu açar ve konsola bilgilendirme mesajı yazar
    @Override
    public void turnOn() {
        super.turnOn();
        System.out.println("[" + id + "]Soğutucu açıldı");
    }

    // Sistem açıksa sera sıcaklığını soğutma hızı kadar düşürür
    @Override
    public void applyEffect(Greenhouse greenhouse) {
        if (greenhouse == null) {
            return;
        }
        if (isOn()) {
            greenhouse.temperature -= coolingRate;
        }
    }

    // Güncel soğutma hızını döndürür
    public double getCoolingRate() {
        return coolingRate;
    }

    // Soğutma hızını negatif olmayacak şekilde günceller
    public void setCoolingRate(double coolingRate) {
        this.coolingRate = Math.max(0.0, coolingRate);
    }
}