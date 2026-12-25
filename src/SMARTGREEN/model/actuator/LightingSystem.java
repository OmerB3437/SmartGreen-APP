package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;
import SMARTGREEN.model.monitoring.Alert;
import SMARTGREEN.model.plant.Plant;
import SMARTGREEN.model.sensor.Sensor;

/**
 * Sera ışık seviyesini artıran aydınlatma aktüatörü.
 * Işık bitkinin alt sınırının altına düşünce Alert oluşturur ve aydınlatmayı açar.
 */
public class LightingSystem extends Actuator {
    // Her adımda ışık seviyesine eklenecek değer (lux)
    private double lightRate;
    // Henüz çözülmemiş son uyarı
    private Alert activeAlert;

    public LightingSystem(String id, boolean isOn, double lightRate) {
        super(id, isOn, 15000.0, 25000.0,
                "Işık Seviyesi / Aydınlatma", PlantMetric.LIGHT);
        setLightRate(lightRate);
    }

    // Işık düşükse Alert oluşturur ve aydınlatmayı aynı anda açar
    public Alert alertVeAydinlat(Sensor sensor, Plant plant, Greenhouse greenhouse) {
        if (sensor == null || plant == null || greenhouse == null) {
            return null;
        }
        SafeRange range = resolveRange(plant);

        boolean noActiveAlert = activeAlert == null || activeAlert.isResolved();

        if (noActiveAlert && sensor.getCurrentValue() < range.minSafe()) {
            activeAlert = new Alert(sensor, range.minSafe(), range.maxSafe(),
                    Alert.Severity.WARNING);
            System.out.println(activeAlert.getMessage());
        }

        aydinlatAlert(activeAlert, greenhouse);
        return activeAlert;
    }

    // Alert'teki güvenli aralığa göre bir aydınlatma adımı uygular
    public void aydinlatAlert(Alert alert, Greenhouse greenhouse) {
        if (alert == null || greenhouse == null || alert.isResolved()) {
            return;
        }

        if (greenhouse.lightLevel < alert.getMinSafeValue()) {
            startLighting(greenhouse);
        }

        if (greenhouse.lightLevel >= alert.getMinSafeValue()) {
            turnOff();
            if (greenhouse.lightLevel <= alert.getMaxSafeValue()) {
                alert.resolve();
            }
        }
    }

    private void startLighting(Greenhouse greenhouse) {
        turnOn();
        applyEffect(greenhouse);
    }

    @Override
    public void onLowValue(Greenhouse greenhouse, Plant plant) {
        startLighting(greenhouse);
    }

    @Override
    public void onHighValue(Greenhouse greenhouse, Plant plant) {
        turnOff();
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

    @Override
    public double readValue(Greenhouse greenhouse) {
        return greenhouse == null ? Double.NaN : greenhouse.lightLevel;
    }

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
            throw new IllegalArgumentException("Işık artırma miktarı geçersiz.");
        }
        this.lightRate = lightRate;
    }
}