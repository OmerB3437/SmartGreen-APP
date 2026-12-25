package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;
import SMARTGREEN.model.monitoring.Alert;
import SMARTGREEN.model.plant.Plant;
import SMARTGREEN.model.sensor.Sensor;

/**
 * Sera toprak nemini artıran sulama aktüatörü.
 * Nem bitkinin alt sınırının altına düşünce Alert oluşturur ve sulamayı açar.
 */
public class IrrigationSystem extends Actuator {
    // Her adımda toprak nemine eklenecek değer
    private double irrigationRate;
    // Henüz çözülmemiş son uyarı
    private Alert activeAlert;

    public IrrigationSystem(String id, boolean isOn, double irrigationRate) {
        super(id, isOn, 30.0, 70.0, "Toprak Nemi", PlantMetric.SOIL_MOISTURE);
        setIrrigationRate(irrigationRate);
    }

    // Nem düşükse Alert oluşturur ve sulamayı aynı anda açar
    public Alert alertVeSula(Sensor sensor, Plant plant, Greenhouse greenhouse) {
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

        sulaAlert(activeAlert, greenhouse);
        return activeAlert;
    }

    // Alert'teki güvenli aralığa göre bir sulama adımı uygular
    public void sulaAlert(Alert alert, Greenhouse greenhouse) {
        if (alert == null || greenhouse == null || alert.isResolved()) {
            return;
        }

        if (greenhouse.soilMoisture < alert.getMinSafeValue()) {
            startIrrigation(greenhouse);
        }

        if (greenhouse.soilMoisture >= alert.getMinSafeValue()) {
            turnOff();
            if (greenhouse.soilMoisture <= alert.getMaxSafeValue()) {
                alert.resolve();
            }
        }
    }

    private void startIrrigation(Greenhouse greenhouse) {
        turnOn();
        applyEffect(greenhouse);
    }

    @Override
    public void onLowValue(Greenhouse greenhouse, Plant plant) {
        startIrrigation(greenhouse);
    }

    @Override
    public void onHighValue(Greenhouse greenhouse, Plant plant) {
        turnOff();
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

    @Override
    public double readValue(Greenhouse greenhouse) {
        return greenhouse == null ? Double.NaN : greenhouse.soilMoisture;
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