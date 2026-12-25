
package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;

/**
 * Sera içindeki hava nemini dengelemekten sorumlu aktüatör.
 * Hava nemi %40-%70 aralığında tutulur.
 * Nem yükseldiğinde havalandırma açılır.
 */
public class VentilationSystem extends Actuator {

    // Tek etki uygulamasında hava neminden düşürülecek değer
    private double ventilationRate;

    public VentilationSystem(String id, boolean isOn, double ventilationRate) {
        super(id, isOn, 40.0, 70.0, "Hava Nemi / Havalandırma");
        setVentilationRate(ventilationRate);
    }

    @Override
    public void turnOn() {
        if (!isOn) {
            super.turnOn();
            System.out.println("[" + id + "] Havalandırma açıldı.");
        }
    }

    @Override
    public void turnOff() {
        if (isOn) {
            super.turnOff();
            System.out.println("[" + id + "] Havalandırma kapatıldı.");
        }
    }

    // Greenhouse içerisindeki hava nemini okur
    @Override
    public double readValue(Greenhouse greenhouse) {
        return greenhouse == null ? Double.NaN : greenhouse.humidity;
    }

    // Nem güvenli aralığın altına indiğinde havalandırma açılmaz
    @Override
    public void onLowValue(Greenhouse greenhouse) {
        turnOff();
        System.out.println("Hava nemi düşük, havalandırma kapalı tutuluyor.");
    }

    // Nem güvenli aralığın üzerine çıktığında havalandırma açılır
    @Override
    public void onHighValue(Greenhouse greenhouse) {
        turnOn();
        applyEffect(greenhouse);
    }

    // Havalandırma açıkken hava nemini azaltır
    @Override
    public void applyEffect(Greenhouse greenhouse) {
        if (greenhouse == null || !isOn()) {
            return;
        }

        greenhouse.humidity = Math.max(
                0.0,
                greenhouse.humidity - ventilationRate
        );
    }

    public double getVentilationRate() {
        return ventilationRate;
    }

    public void setVentilationRate(double ventilationRate) {
        if (!Double.isFinite(ventilationRate) || ventilationRate < 0) {
            throw new IllegalArgumentException("Geçersiz havalandırma hızı.");
        }

        this.ventilationRate = ventilationRate;
    }
}
