package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;
import SMARTGREEN.model.monitoring.Alert;
import SMARTGREEN.model.plant.Plant;

public class CoolingSystem extends Actuator {
    private double coolingRate;
    private final Actuator pairedHeater;

    public CoolingSystem(String id, boolean isOn, double coolingRate, Actuator pairedHeater) {
        super(id, isOn, 15.0, 30.0, "Sıcaklık / Soğutucu");
        setCoolingRate(coolingRate);
        this.pairedHeater = pairedHeater;
    }

    // Alert'teki güvenli aralığa göre soğutur. Her çağrı bir soğutma adımıdır.
    public void soguturAlert(Alert alert, Greenhouse greenhouse) {
        if (alert == null || greenhouse == null || alert.isResolved()) {
            return;
        }
        // Yalnızca sıcaklık uyarıları (sensör birimi "°C" varsayıldı)
        if (!"°C".equals(alert.getUnit())) {
            return;
        }

        // Alert eski değeri saklar, bu yüzden güncel sıcaklığa bakılır
        if (greenhouse.temperature > alert.getMaxSafeValue()) {
            startCooling(greenhouse);
        }

        if (greenhouse.temperature <= alert.getMaxSafeValue()) {
            turnOff();
            if (greenhouse.temperature >= alert.getMinSafeValue()) {
                alert.resolve();
            }
        }
    }

    private void startCooling(Greenhouse greenhouse) {
        if (pairedHeater != null) {
            pairedHeater.turnOff();
        }
        turnOn();
        applyEffect(greenhouse);
    }

    @Override
    public void onHighValue(Greenhouse greenhouse, Plant plant) {
        startCooling(greenhouse);
    }

    // Sıcaklık düşükse soğutucu çalışmamalı
    @Override
    public void onLowValue(Greenhouse greenhouse, Plant plant) {
        turnOff();
    }

    @Override
    public void turnOn() {
        if (!isOn) {
            super.turnOn();
            System.out.println("[" + id + "] Soğutucu açıldı");
        }
    }

    @Override
    public void turnOff() {
        if (isOn) {
            super.turnOff();
            System.out.println("[" + id + "] Soğutucu kapatıldı");
        }
    }

    @Override
    public double readValue(Greenhouse greenhouse) {
        return greenhouse == null ? Double.NaN : greenhouse.temperature;
    }

    @Override
    public void applyEffect(Greenhouse greenhouse) {
        if (greenhouse == null || !isOn()) {
            return;
        }
        greenhouse.temperature -= coolingRate;
    }

    public double getCoolingRate() {
        return coolingRate;
    }

    public void setCoolingRate(double coolingRate) {
        this.coolingRate = Math.max(0.0, coolingRate);
    }
}