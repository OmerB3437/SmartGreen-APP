
package SMARTGREEN.service;

import SMARTGREEN.model.sensor.Sensor;
import SMARTGREEN.repository.SensorRepository;
import java.util.List;
import java.util.ArrayList;

// Sensör işlemlerini yöneten servis.
// Verileri SensorRepository üzerinden yönetir.
public class SensorService {

    private final SensorRepository sensorRepository;

    public SensorService(SensorRepository sensorRepository) {
        if (sensorRepository == null) {
            throw new IllegalArgumentException(
                    "SensorRepository cannot be null."
            );
        }
        this.sensorRepository = sensorRepository;
    }

    // Yeni sensör ekler.
    public void addSensor(Sensor sensor) {
        if (!sensorRepository.addSensor(sensor)) {
            throw new IllegalArgumentException(
                    "Sensor is null or already exists."
            );
        }
    }

    // Sensörü ID bilgisine göre siler.
    public void removeSensor(String id) {
        if (!sensorRepository.removeSensor(id)) {
            throw new IllegalArgumentException(
                    "Sensor not found: " + id
            );
        }
    }

    // Sensörü ID bilgisine göre bulur.
    public Sensor findSensor(String id) {
        Sensor sensor = sensorRepository.findByID(id);

        if (sensor == null) {
            throw new IllegalArgumentException(
                    "Sensor not found: " + id
            );
        }

        return sensor;
    }

    // Bütün sensörleri getirir.
    public List<Sensor> getAllSensors() {
        return sensorRepository.getAllSensors();
    }

    // Yalnızca aktif sensörleri getirir.
    public List<Sensor> getActiveSensors() {
        return sensorRepository.getActiveSensors();
    }

    // Belirli bir bölgedeki sensörleri getirir.
    public List<Sensor> getSensorsByLocation(String location) {
        return sensorRepository.getSensorsByLocation(location);
    }

    // Bütün aktif sensörlerden yeni ölçüm alır.
    public void updateAllActiveSensors() {
        sensorRepository.updateAllActiveSensor();
    }

    // ID bilgisine göre sensörden yeni ölçüm alır.
    public double readSensor(String id) {
        return readSensor(findSensor(id));
    }

    // Sensör nesnesinden yeni ölçüm alır.
    public double readSensor(Sensor sensor) {
        if (sensor == null) {
            throw new IllegalArgumentException(
                    "Sensor cannot be null."
            );
        }

        return sensor.readValue();
    }

    // Bütün sensörlerin mevcut durumunu yazdırır.
    public void printAllReadings() {
        List<Sensor> sensors = getAllSensors();

        if (sensors.isEmpty()) {
            System.out.println("No sensors found.");
            return;
        }

        for (Sensor sensor : sensors) {
            System.out.println(sensor);
        }
    }

    // Toplam ve aktif sensör sayısını gösterir.
    public void printSummary() {
        System.out.println(
                "[Sensor Service] Total sensors: "
                        + getAllSensors().size()
                        + ", active: "
                        + getActiveSensors().size()
        );
    }

    @Override
    public String toString() {
        return "Sensor Service";
    }
}
