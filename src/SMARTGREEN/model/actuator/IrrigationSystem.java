package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;

/**
 * Sera toprak nemini korumaktan sorumlu sulama aktüatörü sınıfı.
 * Güvenli nem aralığını (30.0 - 70.0) denetler, nem düştüğünde sulamayı açıp
 * etki uygular ve üst eşikte kapatır.
 */
public class IrrigationSystem extends Actuator {
    // Tek etki uygulamasında toprak nemine eklenecek değer
    private double irrigationRate;

    // Kimlik, başlangıç durumu ve sulama hızı ile sulama sistemi oluşturur; hızı negatif olamaz
    public IrrigationSystem(String id, boolean isOn, double irrigationRate) {
        super(id, isOn, 30.0, 70.0, "Toprak Nemi");
        setIrrigationRate(irrigationRate);
    }

    @Override
    public void turnOn() {
        if (!isOn) {
            super.turnOn();
            System.out.println("[" + id + "] Sulama sistemi açıldı.");
        }
    }

    @Override
    public void turnOff() {
        if (isOn) {
            super.turnOff();
            System.out.println("[" + id + "] Sulama sistemi kapatıldı.");
        }
    }

    // Sera nesnesinden güncel toprak nemini okur (Actuator ile aynı görünürlük: public)
    @Override
    public double readValue(Greenhouse greenhouse) {
        return greenhouse == null ? 0.0 : greenhouse.soilMoisture;
    }

    @Override
    public void onLowValue(Greenhouse greenhouse) {
        turnOn();
        applyEffect(greenhouse);
    }

    @Override
    public void onHighValue(Greenhouse greenhouse) {
        turnOff();
    }

    @Override
    public void applyEffect(Greenhouse greenhouse) {
        if (greenhouse == null || !isOn()) {
            return;
        }
        greenhouse.soilMoisture += irrigationRate;
    }

    public double getIrrigationRate() {
        return irrigationRate;
    }

    public void setIrrigationRate(double irrigationRate) {
        if (!Double.isFinite(irrigationRate) || irrigationRate < 0) {
            throw new IllegalArgumentException("Geçersiz sulama hızı");
        }

        this.irrigationRate = irrigationRate;
    }
}