package SMARTGREEN.automation;

import SMARTGREEN.model.actuator.Actuator;
import SMARTGREEN.model.actuator.CoolingSystem;
import SMARTGREEN.model.actuator.HeatingSystem;
import SMARTGREEN.model.actuator.IrrigationSystem;
import SMARTGREEN.model.actuator.LightingSystem;
import SMARTGREEN.model.actuator.VentilationSystem;
import SMARTGREEN.model.plant.Plant;
import SMARTGREEN.model.sensor.HumiditySensor;
import SMARTGREEN.model.sensor.LightSensor;
import SMARTGREEN.model.sensor.Sensor;
import SMARTGREEN.model.sensor.SoilMoistureSensor;
import SMARTGREEN.model.sensor.TemperatureSensor;
import SMARTGREEN.service.SensorService;

import java.util.ArrayList;
import java.util.List;

// Sensör değerlerini bitkinin ideal değerleriyle karşılaştırıp
// aktüatörleri otomatik açıp kapatan kontrolcü.
// Sensör listesini kendisi tutmaz; sensörleri her döngüde SensorService'ten alır.
public class AutomationController {

    private final SensorService sensorService;                  // sensörlerin alındığı servis
    private final List<Actuator> actuators = new ArrayList<>(); // kontrol edilen aktüatörler
    private Plant targetPlant;                                  // ideal değerleri kullanılan bitki
    private boolean enabled = true;                             // otomasyon açık mı

    public AutomationController(SensorService sensorService, Plant targetPlant) {
        if (sensorService == null) {
            throw new IllegalArgumentException("SensorService cannot be null.");
        }
        this.sensorService = sensorService;
        setTargetPlant(targetPlant);
    }

    // Yeni aktüatör ekler, null ise hata verir
    public void addActuator(Actuator actuator) {
        if (actuator == null) {
            throw new IllegalArgumentException("Actuator cannot be null.");
        }
        actuators.add(actuator);
    }

    // Hedef bitkiyi değiştirir, null ise hata verir
    public void setTargetPlant(Plant targetPlant) {
        if (targetPlant == null) {
            throw new IllegalArgumentException("Plant cannot be null.");
        }
        this.targetPlant = targetPlant;
    }

    public Plant getTargetPlant() {
        return targetPlant;
    }

    // Otomasyonu açar veya kapatır
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        System.out.println("Automation is " + (enabled ? "ON." : "OFF."));
    }

    public boolean isEnabled() {
        return enabled;
    }

    // Tek bir kontrol döngüsü: aktif sensörlerin son değerine bakar ve gerekli aktüatörü açar/kapatır.
    // Yeni ölçümü SimulationEngine aldığı için burada readValue() değil getCurrentValue() kullanılır.
    public void runCycle() {
        if (!enabled) {
            System.out.println("Automation is OFF, cycle skipped.");
            return;
        }
        for (Sensor sensor : sensorService.getActiveSensors()) {
            // Exception handling: bir sensördeki hata diğerlerini durdurmasın
            try {
                double value = sensor.getCurrentValue(); // son ölçülen değer
                control(sensor, value);
            } catch (Exception e) {
                System.out.println("Error in " + sensor.getName() + ": " + e.getMessage());
            }
        }
    }

    // Overloading: kontrol döngüsünü istenen sayıda tekrarlar
    public void runCycle(int count) {
        if (count <= 0) {
            throw new IllegalArgumentException("Count must be greater than 0.");
        }
        for (int i = 1; i <= count; i++) {
            System.out.println("--- Cycle " + i + " ---");
            runCycle();
        }
    }

    // Sensör tipine göre doğru aktüatörü yönetir
    private void control(Sensor sensor, double value) {
        if (sensor instanceof TemperatureSensor) {
            // Soğuksa ısıt, sıcaksa soğut, normalse ikisini de kapat
            boolean tooCold = value < targetPlant.getMinIdealTemperature();
            boolean tooHot = value > targetPlant.getMaxIdealTemperature();
            switchActuators(HeatingSystem.class, tooCold);
            switchActuators(CoolingSystem.class, tooHot);
        } else if (sensor instanceof HumiditySensor) {
            // Nem çok yüksekse havalandır
            switchActuators(VentilationSystem.class, value > targetPlant.getMaxIdealHumidity());
        } else if (sensor instanceof SoilMoistureSensor) {
            // Toprak kuruysa sula
            switchActuators(IrrigationSystem.class, value < targetPlant.getMinIdealSoilMoisture());
        } else if (sensor instanceof LightSensor) {
            // Işık azsa aydınlat
            switchActuators(LightingSystem.class, value < targetPlant.getMinIdealLight());
        }
    }

    // Verilen tipteki tüm aktüatörleri açar (true) veya kapatır (false)
    private void switchActuators(Class<? extends Actuator> type, boolean turnOn) {
        for (Actuator actuator : actuators) {
            if (type.isInstance(actuator)) {
                if (turnOn) {
                    actuator.turnOn();
                } else {
                    actuator.turnOff();
                }
            }
        }
    }

    // Otomasyonun kısa özetini yazdırır
    public void printSummary() {
        System.out.println("[Automation] " + this);
    }

    // Overriding: kontrolcünün kısa özetini döndürür
    @Override
    public String toString() {
        return "AutomationController [plant=" + targetPlant.getName()
                + ", sensors=" + sensorService.getActiveSensors().size()
                + ", actuators=" + actuators.size()
                + ", enabled=" + enabled + "]";
    }
}
