package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;

/**
 * Sera içindeki aydınlatma seviyesini artırmaktan sorumlu aktüatör sınıfı.
 * Güvenli ışık aralığını (300.0 - 500.0) denetler, ışık düştüğünde aydınlatmayı
 * açıp ortam ışık değerini yükseltir ve üst eşikte sistemi kapatır.
 */
public class LightingSystem extends Actuator {
    // Tek etki uygulamasında ışık seviyesine eklenecek değer
    private double lightRate;

    // Kimlik, başlangıç durumu ve ışık hızı ile aydınlatma sistemi oluşturur; hızı negatif olamaz
    public LightingSystem(String id, boolean isOn, double lightRate) {
        // Güvenli ışık eşiklerini (300.0 - 500.0) ve etiketi üst sınıfa iletir
        super(id, isOn, 300.0, 500.0, "Işık Seviyesi / Aydınlatma");
        setLightRate(lightRate);
    }

    // Aydınlatmayı açar ve konsola bilgilendirme mesajı yazar
    @Override
    public void turnOn() {
        if (!isOn) {
            super.turnOn();
            System.out.println("[" + id + "] Aydınlatma açıldı.");
        }
    }

    // Aydınlatmayı kapatır ve konsola bilgilendirme mesajı yazar
    @Override
    public void turnOff() {
        if (isOn) {
            super.turnOff();
            System.out.println("[" + id + "] Aydınlatma kapatıldı.");
        }
    }

    // Sera nesnesinden güncel ışık miktarını okur
    @Override
    protected double readValue(Greenhouse greenhouse) {
        return greenhouse.lightLevel;
    }

    // Işık güvenli aralığın altına indiğinde aydınlatmayı açıp etki uygular
    @Override
    protected void onLowValue(Greenhouse greenhouse) {
        turnOn();
        applyEffect(greenhouse);
    }

    // Işık güvenli aralığın üzerine çıktığında aydınlatmayı kapatır
    @Override
    protected void onHighValue(Greenhouse greenhouse) {
        turnOff();
    }

    // Sistem açıksa sera ışık seviyesini aydınlatma hızı kadar artırır
    @Override
    public void applyEffect(Greenhouse greenhouse) {
        if (greenhouse == null || !isOn()) {
            return;
        }
        greenhouse.lightLevel += lightRate;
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