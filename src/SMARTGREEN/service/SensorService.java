package SMARTGREEN.service;

import SMARTGREEN.model.sensor.Sensor;
import SMARTGREEN.repository.SensorRepository;

import java.util.List;

// Sensör işlemlerini yöneten servis.
// Veriyi kendisi tutmaz; tüm işlemler için SensorRepository'yi kullanır,
// sadece hatalı durumları anlaşılır hata mesajına çevirir.
public class SensorService {

    private final SensorRepository sensorRepository; // sensör deposu

    public SensorService(SensorRepository sensorRepository) {
        if (sensorRepository == null) {
            throw new IllegalArgumentException("SensorRepository cannot be null.");
        }
        this.sensorRepository = sensorRepository;
    }

    // Yeni sensör ekler; depo false döndürürse (null veya aynı id) hata verir
    public void addSensor(Sensor sensor) {
        if (!sensorRepository.addSensor(sensor)) {
            throw new IllegalArgumentException("Sensor is null or already exists.");
        }
    }

    // Sensörü id'ye göre siler; bulunamazsa hata verir
    public void removeSensor(String id) {
        if (!sensorRepository.removeSensor(id)) {
            throw new IllegalArgumentException("Sensor not found: " + id);
        }
    }

    // Sensörü id'ye göre bulur, yoksa hata verir
    public Sensor findSensor(String id) {
        Sensor sensor = sensorRepository.findByID(id);
        if (sensor == null) {
            throw new IllegalArgumentException("Sensor not found: " + id);
        }
        return sensor;
    }

    // Tüm sensörleri döndürür
    public List<Sensor> getAllSensors() {
        return sensorRepository.getAllSensors();
    }

    // Sadece aktif sensörleri döndürür
    public List<Sensor> getActiveSensors() {
        return sensorRepository.getActiveSensors();
    }

    // Belirli bir bölgedeki sensörleri döndürür
    public List<Sensor> getSensorsByLocation(String location) {
        return sensorRepository.getSensorsByLocation(location);
    }

    // Tüm aktif sensörlerden yeni ölçüm alır
    public void updateAllActiveSensors() {
        sensorRepository.updateAllActiveSensor();
    }

    // id'ye göre sensörden yeni ölçüm alır
    public double readSensor(String id) {
        return readSensor(findSensor(id));
    }

    // Overloading: sensör nesnesinden yeni ölçüm alır (polymorphism)
    public double readSensor(Sensor sensor) {
        if (sensor == null) {
            throw new IllegalArgumentException("Sensor cannot be null.");
        }
        return sensor.readValue();
    }

    // Tüm sensörlerin durumunu yazdırır (Sensor.toString kullanılır)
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

    // Toplam ve aktif sensör sayısını yazdırır
    public void printSummary() {
        System.out.println("[Sensor Service] Total sensors: " + getAllSensors().size()
                + ", active: " + getActiveSensors().size());
    }

    // Overriding: servis adını döndürür
    @Override
    public String toString() {
        return "Sensor Service";
    }
}

   
