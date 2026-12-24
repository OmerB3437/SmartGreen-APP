package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;

/**
 * Sera içindeki hava sirkülasyonunu artırmaktan sorumlu havalandırma aktüatörü sınıfı.
 * Güvenli havalandırma aralığını (10.0 - 50.0) denetler, hava düştüğünde sistemi
 * açıp ortam havalandırma seviyesini yükseltir ve üst eşikte kapatır.
 */
public class VentilationSystem extends Actuator {
    // Tek etki uygulamasında havalandırma seviyesine eklenecek değer
    private double ventilationRate;

    // Kimlik, başlangıç durumu ve havalandırma hızı ile havalandırma sistemi oluşturur; hızı negatif olamaz
    public VentilationSystem(String id, boolean isOn, double ventilationRate) {
        // Güvenli havalandırma eşiklerini (10.0 - 50.0) ve etiketi üst sınıfa iletir
        super(id, isOn, 10.0, 50.0, "Havalandırma Seviyesi");
        setVentilationRate(ventilationRate);
    }

    // Havalandırmayı açar ve konsola bilgilendirme mesajı yazar
    @Override
    public void turnOn() {
        if (!isOn) {
            super.turnOn();
            System.out.println("[" + id + "] Havalandırma açıldı.");
        }
    }

    // Havalandırmayı kapatır ve konsola bilgilendirme mesajı yazar
    @Override
    public void turnOff() {
        if (isOn) {
            super.turnOff();
            System.out.println("[" + id + "] Havalandırma kapatıldı.");
        }
    }

    // Sera nesnesinden güncel havalandırma seviyesini okur
    @Override
    public double readValue(Greenhouse greenhouse) {
        return greenhouse == null ? 0.0 : greenhouse.ventilationLevel;
    }

    // Hava güvenli aralığın altına indiğinde havalandırmayı açıp etki uygular
    @Override
    public void onLowValue(Greenhouse greenhouse) {
        turnOn();
        applyEffect(greenhouse);
    }

    // Hava güvenli aralığın üzerine çıktığında havalandırmayı kapatır
    @Override
    public void onHighValue(Greenhouse greenhouse) {
        turnOff();
    }

    // Sistem açıksa sera havalandırma seviyesini havalandırma hızı kadar artırır
    @Override
    public void applyEffect(Greenhouse greenhouse) {
        if (greenhouse == null || !isOn()) {
            return;
        }
        greenhouse.ventilationLevel += ventilationRate;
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