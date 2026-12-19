
package SMARTGREEN.simulation;

import SMARTGREEN.model.sensor.Sensor;
import SMARTGREEN.model.actuator.Actuator;
import SMARTGREEN.model.greenhouse.Greenhouse;
import SMARTGREEN.service.SensorService;

import java.util.ArrayList;
import java.util.List;

/**
 * SimulationEngine sınıfı, akıllı seranın simülasyon sürecini yönetir.
 *
 * Sensörlerden ölçüm alır ve çalışan aktüatörlerin sera üzerindeki
 * etkilerini uygular.
 */
public class SimulationEngine {

    // Sensörleri yönetmek ve ölçüm almak için kullanılan servis.
    private final SensorService sensorService;

    // Serada bulunan aktüatörleri saklayan liste.
    private final List<Actuator> actuators;

    // Aktüatörlerin üzerinde işlem yapacağı sera nesnesi.
    private final Greenhouse greenhouse;

    // Simülasyonun aktif olup olmadığını takip eder.
    private boolean running;

    /**
     * SimulationEngine oluşturulur.
     *
     * Gerekli nesneler dışarıdan parametre olarak alınır.
     */
    public SimulationEngine(
            SensorService sensorService,
            Greenhouse greenhouse,
            List<Actuator> actuators) {

        if (sensorService == null || greenhouse == null || actuators == null) {
            throw new IllegalArgumentException(
                    "Simulation dependencies cannot be null."
            );
        }

        this.sensorService = sensorService;
        this.greenhouse = greenhouse;
        this.actuators = new ArrayList<>(actuators);

        this.running = false;
    }

    /**
     * Simülasyonu başlatır.
     */
    public void startSimulation() {
        running = true;
        System.out.println("Greenhouse simulation started.");
    }

    /**
     * Simülasyonu durdurur.
     */
    public void stopSimulation() {
        running = false;
        System.out.println("Greenhouse simulation stopped.");
    }

    /**
     * Simülasyonun bir adımını gerçekleştirir.
     *
     * Önce aktif sensörlerden ölçüm alınır.
     * Ardından açık olan aktüatörlerin etkileri uygulanır.
     */
    public void runSimulationStep() {

        // Simülasyon çalışmıyorsa işlem yapılmaz.
        if (!running) {
            System.out.println("Simulation is not running.");
            return;
        }

        System.out.println("\n--- Simulation Step ---");

        // 1. Aktif sensörlerin güncel değerleri okunur.
        for (Sensor sensor : sensorService.getAllSensors()) {

            if (sensor.isSensorActive()) {

                double value = sensorService.readSensor(sensor);

                System.out.println(
                        sensor.getName() + ": "
                                + value + " " + sensor.getUnit()
                );
            }
        }

        // 2. Açık olan aktüatörler sera üzerindeki etkilerini uygular.
        for (Actuator actuator : actuators) {

            if (actuator.isOn()) {
                actuator.applyEffect(greenhouse);
            }
        }
    }

    /**
     * Belirlenen sayıda simülasyon adımı çalıştırır.
     *
     * Örneğin 5 verilirse simülasyon 5 döngü boyunca çalışır.
     */
    public void runSimulation(int numberOfSteps) {

        if (numberOfSteps <= 0) {
            throw new IllegalArgumentException(
                    "Number of steps must be greater than zero."
            );
        }

        startSimulation();

        for (int i = 1; i <= numberOfSteps && running; i++) {

            System.out.println("\nSimulation Cycle: " + i);

            runSimulationStep();
        }

        stopSimulation();
    }

    /**
     * Simülasyonun çalışma durumunu döndürür.
     */
    public boolean isRunning() {
        return running;
    }

    /**
     * Aktüatör listesinin bir kopyasını döndürür.
     * Böylece sınıfın kendi listesi dışarıdan doğrudan değiştirilemez.
     */
    public List<Actuator> getActuators() {
        return new ArrayList<>(actuators);
    }
}
