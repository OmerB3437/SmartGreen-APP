package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;

/**
 * Sera sıcaklığını düşürmekten sorumlu soğutma aktüatörü sınıfı.
 * Güvenli sıcaklık aralığını (15.0 - 30.0 °C) denetler, gerekirse eşleşen ısıtıcıyı
 * kapatır ve açık durumdayken soğutma hızı kadar sıcaklığı azaltır.
 */
public class CoolingSystem extends Actuator {
    // Tek etki uygulamasında sıcaklıktan düşürülecek değer (°C)
    private double coolingRate;
    // Sıcaklık yükseldiğinde otomatik kapatılacak eşleşen ısıtıcı aktüatörü
    private final Actuator pairedHeater;

    // Kimlik, başlangıç durumu, soğutma hızı ve eşleşen ısıtıcı ile soğutma sistemi oluşturur
    public CoolingSystem(String id, boolean isOn, double coolingRate, Actuator pairedHeater) {
        // Güvenli sıcaklık eşiklerini (15.0 - 30.0 °C) ve etiketi üst sınıfa iletir
        super(id, isOn, 15.0, 30.0, "Sıcaklık / Soğutucu");
        setCoolingRate(coolingRate);
        this.pairedHeater = pairedHeater;
    }

    // Soğutucuyu açar ve konsola bilgilendirme mesajı yazar
    @Override
    public void turnOn() {
        if (!isOn) {
            super.turnOn();
            System.out.println("[" + id + "] Soğutucu açıldı");
        }
    }

    // Soğutucuyu kapatır ve konsola bilgilendirme mesajı yazar
    @Override
    public void turnOff() {
        if (isOn) {
            super.turnOff();
            System.out.println("[" + id + "] Soğutucu kapatıldı");
        }
    }

    // Sera nesnesinden güncel sıcaklık değerini okur (Actuator ile aynı görünürlük: public)
    @Override
    public double readValue(Greenhouse greenhouse) {
        return greenhouse == null ? 0.0 : greenhouse.temperature;
    }

    // Sıcaklık güvenli aralığın üzerine çıktığında ısıtıcıyı kapatıp soğutmayı devreye alır
    @Override
    public void onHighValue(Greenhouse greenhouse) {
        if (pairedHeater != null) {
            pairedHeater.turnOff();
        }
        turnOn();
        applyEffect(greenhouse);
    }

    // Sistem açıksa sera sıcaklığını soğutma hızı kadar düşürür
    @Override
    public void applyEffect(Greenhouse greenhouse) {
        if (greenhouse == null || !isOn()) {
            return;
        }
        greenhouse.temperature -= coolingRate;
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