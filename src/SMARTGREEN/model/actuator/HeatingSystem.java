package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;
import SMARTGREEN.model.monitoring.Alert;
import SMARTGREEN.model.plant.Plant;
import SMARTGREEN.model.sensor.Sensor;

/**
 * Sera sıcaklığını artıran ısıtma aktüatörü.
 * Sıcaklık bitkinin alt sınırının altına düşünce Alert oluşturur ve ısıtmayı açar.
 */
public class HeatingSystem extends Actuator {
    // Her adımda sıcaklığa eklenecek değer (°C)
    private double heatingRate;
    // Isıtma başlarken kapatılacak soğutucu
    private final Actuator pairedCooler;
    // Henüz çözülmemiş son uyarı
    private Alert activeAlert;

    public HeatingSystem(String id, boolean isOn, double heatingRate, Actuator pairedCooler) {
        super(id, isOn, 15.0, 30.0, "Sıcaklık / Isıtıcı");
        setHeatingRate(heatingRate);
        this.pairedCooler = pairedCooler;
    }

    public HeatingSystem(String id, boolean isOn, double heatingRate) {
        this(id, isOn, heatingRate, null);
    }

    // Sıcaklık düşükse Alert oluşturur ve ısıtmayı aynı anda açar
    public Alert alertVeIsit(Sensor sensor, Plant plant, Greenhouse greenhouse) {
        if (sensor == null || plant == null || greenhouse == null) {
            return null;
        }
        double min = plant.getMinIdealTemperature();
        double max = plant.getMaxIdealTemperature();

        boolean noActiveAlert = activeAlert == null || activeAlert.isResolved();

        if (noActiveAlert && sensor.getCurrentValue() < min) {
            activeAlert = new Alert(sensor, min, max, Alert.Severity.WARNING);
            System.out.println(activeAlert.getMessage());
        }

        isitAlert(activeAlert, greenhouse);
        return activeAlert;
    }

    // Alert'teki güvenli aralığa göre bir ısıtma adımı uygular
    public void isitAlert(Alert alert, Greenhouse greenhouse) {
        if (alert == null || greenhouse == null || alert.isResolved()) {
            return;
        }
        // Yalnızca sıcaklık uyarıları
        if (!"°C".equals(alert.getUnit())) {
            return;
        }

        if (greenhouse.temperature < alert.getMinSafeValue()) {
            startHeating(greenhouse);
        }

        if (greenhouse.temperature >= alert.getMinSafeValue()) {
            turnOff();
            if (greenhouse.temperature <= alert.getMaxSafeValue()) {
                alert.resolve();
            }
        }
    }

    private void startHeating(Greenhouse greenhouse) {
        if (pairedCooler != null) {
            pairedCooler.turnOff();
        }
        turnOn();
        applyEffect(greenhouse);
    }

    @Override
    public void onLowValue(Greenhouse greenhouse, Plant plant) {
        startHeating(greenhouse);
    }

    @Override
    public void onHighValue(Greenhouse greenhouse, Plant plant) {
        turnOff();
    }

    @Override
    public void turnOn() {
        if (!isOn) {
            super.turnOn();
            System.out.println("[" + id + "] Isıtıcı açıldı");
        }
    }

    @Override
    public void turnOff() {
        if (isOn) {
            super.turnOff();
            System.out.println("[" + id + "] Isıtıcı kapatıldı");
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
        greenhouse.temperature += heatingRate;
    }

    public double getHeatingRate() {
        return heatingRate;
    }

    public void setHeatingRate(double heatingRate) {
        this.heatingRate = Math.max(0.0, heatingRate);
    }
}