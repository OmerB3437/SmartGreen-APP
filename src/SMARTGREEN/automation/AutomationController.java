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

import java.util.ArrayList;
import java.util.List;

// Sensör değerlerini bitkinin ideal değerleriyle karşılaştırıp
// aktüatörleri otomatik açıp kapatan kontrolcü
public class AutomationController {

    private final List<Sensor> sensors = new ArrayList<>();     // izlenen sensörler
    private final List<Actuator> actuators = new ArrayList<>(); // kontrol edilen aktüatörler
    private Plant targetPlant;                                  // ideal değerleri kullanılan bitki
    private boolean enabled = true;                             // otomasyon açık mı

    public AutomationController(Plant targetPlant) {
        setTargetPlant(targetPlant);
    }

    // Yeni sensör ekler, null ise hata verir
    public void addSensor(Sensor sensor) {
        if (sensor == null) {
            throw new IllegalArgumentException("Sensor cannot be null.");
        }
        sensors.add(sensor);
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

    // Tek bir kontrol döngüsü: her sensörü okur ve gerekli aktüatörü açar/kapatır
    public void runCycle() {
        if (!enabled) {
            System.out.println("Automation is OFF, cycle skipped.");
            return;
        }
        for (Sensor sensor : sensors) {
            // Exception handling: bir sensördeki hata diğerlerini durdurmasın
            try {
                double value = sensor.readValue(); // polymorphism: her sensör kendi değerini hesaplar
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

    // Overriding: kontrolcünün kısa özetini döndürür
    @Override
    public String toString() {
        return "AutomationController [plant=" + targetPlant.getName()
                + ", sensors=" + sensors.size()
                + ", actuators=" + actuators.size()
                + ", enabled=" + enabled + "]";
    }
}
