package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;
import SMARTGREEN.model.monitoring.Alert;
import SMARTGREEN.model.plant.Plant;
import SMARTGREEN.model.sensor.Sensor;

/**
 * Sera hava nemini düşüren havalandırma aktüatörü.
 * Nem bitkinin üst sınırını aşınca Alert oluşturur ve havalandırmayı açar.
 */
public class VentilationSystem extends Actuator {
    // Her adımda hava neminden düşülecek değer
    private double ventilationRate;
    // Henüz çözülmemiş son uyarı
    private Alert activeAlert;

    public VentilationSystem(String id, boolean isOn, double ventilationRate) {
        super(id, isOn, 40.0, 70.0, "Hava Nemi / Havalandırma", PlantMetric.HUMIDITY);
        setVentilationRate(ventilationRate);
    }

    // Nem yüksekse Alert oluşturur ve havalandırmayı aynı anda açar
    public Alert alertVeHavalandir(Sensor sensor, Plant plant, Greenhouse greenhouse) {
        if (sensor == null || plant == null || greenhouse == null) {
            return null;
        }
        SafeRange range = resolveRange(plant);

        boolean noActiveAlert = activeAlert == null || activeAlert.isResolved();

        if (noActiveAlert && sensor.getCurrentValue() > range.maxSafe()) {
            activeAlert = new Alert(sensor, range.minSafe(), range.maxSafe(),
                    Alert.Severity.WARNING);
            System.out.println(activeAlert.getMessage());
        }

        havalandirAlert(activeAlert, greenhouse);
        return activeAlert;
    }

    // Alert'teki güvenli aralığa göre bir havalandırma adımı uygular
    public void havalandirAlert(Alert alert, Greenhouse greenhouse) {
        if (alert == null || greenhouse == null || alert.isResolved()) {
            return;
        }

        if (greenhouse.humidity > alert.getMaxSafeValue()) {
            startVentilation(greenhouse);
        }

        if (greenhouse.humidity <= alert.getMaxSafeValue()) {
            turnOff();
            if (greenhouse.humidity >= alert.getMinSafeValue()) {
                alert.resolve();
            }
        }
    }

    private void startVentilation(Greenhouse greenhouse) {
        turnOn();
        applyEffect(greenhouse);
    }

    @Override
    public void onLowValue(Greenhouse greenhouse, Plant plant) {
        turnOff();
        System.out.println("Hava nemi düşük, havalandırma kapalı tutuluyor.");
    }

    @Override
    public void onHighValue(Greenhouse greenhouse, Plant plant) {
        startVentilation(greenhouse);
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

    @Override
    public double readValue(Greenhouse greenhouse) {
        return greenhouse == null ? Double.NaN : greenhouse.humidity;
    }

    @Override
    public void applyEffect(Greenhouse greenhouse) {
        if (greenhouse == null || !isOn()) {
            return;
        }
        greenhouse.humidity = Math.max(0.0, greenhouse.humidity - ventilationRate);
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