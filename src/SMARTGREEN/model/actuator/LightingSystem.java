package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;

/**
 * Sera içindeki ışık seviyesini artırmaktan sorumlu aktüatör.
 */
public class LightingSystem extends Actuator {

    private double lightRate;

    public LightingSystem(String id, boolean isOn, double lightRate) {
        // Işık güvenli aralığı: 15.000 - 25.000 lux
        super(id, isOn, 15000.0, 25000.0,
                "Işık Seviyesi / Aydınlatma");

        setLightRate(lightRate);
    }

    @Override
    public void turnOn() {
        if (!isOn) {
            super.turnOn();
            System.out.println("[" + id + "] Aydınlatma açıldı.");
        }
    }

    @Override
    public void turnOff() {
        if (isOn) {
            super.turnOff();
            System.out.println("[" + id + "] Aydınlatma kapatıldı.");
        }
    }

    // Greenhouse üzerinden güncel ışık değerini okur
    @Override
    public double readValue(Greenhouse greenhouse) {
        return greenhouse.lightLevel;
    }

    // Işık düşükse aydınlatmayı açar
    @Override
    public void onLowValue(Greenhouse greenhouse) {
        turnOn();
        applyEffect(greenhouse);
    }

    // Işık yüksekse aydınlatmayı kapatır
    @Override
    public void onHighValue(Greenhouse greenhouse) {
        turnOff();
    }

    // Aydınlatma açıksa sera ışığını artırır
    @Override
    public void applyEffect(Greenhouse greenhouse) {
        if (greenhouse == null || !isOn()) {
            return;
        }

        greenhouse.lightLevel += lightRate;
    }

    public double getLightRate() {
        return lightRate;
    }

    public void setLightRate(double lightRate) {
        if (!Double.isFinite(lightRate) || lightRate < 0.0) {
            throw new IllegalArgumentException(
                    "Işık artırma miktarı geçersiz.");
        }

        this.lightRate = lightRate;
    }
}
