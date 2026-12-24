package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;

/**
 * Sera sıcaklığını artırmaktan sorumlu ısıtma aktüatörü sınıfı.
 * Güvenli sıcaklık aralığını (15.0 - 30.0 °C) denetler, sıcaklık düştüğünde
 * eşleşen soğutucuyu kapatıp ısıtmayı devreye alır ve açıkken sıcaklığı artırır.
 */
public class HeatingSystem extends Actuator {
    // Tek etki uygulamasında sıcaklığa eklenecek değer (°C)
    private double heatingRate;
    // Sıcaklık düştüğünde otomatik kapatılacak eşleşen soğutma aktüatörü
    private final Actuator pairedCooler;

    // Kimlik, başlangıç durumu, ısıtma hızı ve eşleşen soğutucu ile ısıtma sistemi oluşturur
    public HeatingSystem(String id, boolean isOn, double heatingRate, Actuator pairedCooler) {
        // Güvenli sıcaklık eşiklerini (15.0 - 30.0 °C) ve etiketi üst sınıfa iletir
        super(id, isOn, 15.0, 30.0, "Sıcaklık / Isıtıcı");
        setHeatingRate(heatingRate);
        this.pairedCooler = pairedCooler;
    }

    // Eşleşen soğutucu olmadan ısıtma sistemi oluşturmak için aşırı yüklenmiş kurucu
    public HeatingSystem(String id, boolean isOn, double heatingRate) {
        this(id, isOn, heatingRate, null);
    }

    // Isıtıcıyı açar ve konsola bilgilendirme mesajı yazar
    @Override
    public void turnOn() {
        if (!isOn) {
            super.turnOn();
            System.out.println("[" + id + "] Isıtıcı açıldı");
        }
    }

    // Isıtıcıyı kapatır ve konsola bilgilendirme mesajı yazar
    @Override
    public void turnOff() {
        if (isOn) {
            super.turnOff();
            System.out.println("[" + id + "] Isıtıcı kapatıldı");
        }
    }

    // Sera nesnesinden güncel sıcaklık değerini okur (Actuator ile aynı görünürlük: public)
    @Override
    public double readValue(Greenhouse greenhouse) {
        return greenhouse == null ? 0.0 : greenhouse.temperature;
    }

    // Sıcaklık güvenli aralığın altına indiğinde soğutucuyu kapatıp ısıtmayı açar
    @Override
    public void onLowValue(Greenhouse greenhouse) {
        if (pairedCooler != null) {
            pairedCooler.turnOff();
        }
        turnOn();
        applyEffect(greenhouse);
    }

    // Sıcaklık güvenli aralığın üzerine çıktığında ısıtıcıyı kapalı tutar
    @Override
    public void onHighValue(Greenhouse greenhouse) {
        turnOff();
    }

    // Sistem açıksa sera sıcaklığını ısıtma hızı kadar artırır
    @Override
    public void applyEffect(Greenhouse greenhouse) {
        if (greenhouse == null || !isOn()) {
            return;
        }
        greenhouse.temperature += heatingRate;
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