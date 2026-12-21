package SMARTGREEN.service;

import SMARTGREEN.model.sensor.Sensor;
import SMARTGREEN.repository.SensorRepository;

import java.util.List;

// Sensör işlemlerini yöneten servis (ekleme, bulma, okuma)
public class SensorService implements Reportable {

    private final SensorRepository sensorRepository; // sensör deposu

    public SensorService(SensorRepository sensorRepository) {
        this.sensorRepository = sensorRepository;
    }

    // Yeni sensör ekler, null ise hata verir
    public void addSensor(Sensor sensor) {
        if (sensor == null) {
            throw new IllegalArgumentException("Sensor cannot be null.");
        }
        // Aynı id'li sensör varsa depo false döndürür
        if (!sensorRepository.addSensor(sensor)) {
            throw new IllegalArgumentException("Sensor already exists: " + sensor.getId());
        }
    }

    // Tüm sensörleri döndürür
    public List<Sensor> getAllSensors() {
        return sensorRepository.getAllSensors();
    }

    // Sensörü isme göre bulur, yoksa hata verir
    public Sensor findSensor(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Sensor name cannot be null or blank.");
        }
        for (Sensor sensor : sensorRepository.getAllSensors()) {
            if (name.equalsIgnoreCase(sensor.getName())) {
                return sensor;
            }
        }
        throw new IllegalArgumentException("Sensor not found: " + name);
    }

    // Sensörü id'ye göre bulur, yoksa hata verir
    public Sensor findSensorById(String id) {
        Sensor sensor = sensorRepository.findByID(id);
        if (sensor == null) {
            throw new IllegalArgumentException("Sensor not found: " + id);
        }
        return sensor;
    }

    // İsme göre yeni ölçüm alır
    public double readSensor(String name) {
        return readSensor(findSensor(name));
    }

    // Overloading: sensör nesnesinden yeni ölçüm alır (polymorphism)
    public double readSensor(Sensor sensor) {
        if (sensor == null) {
            throw new IllegalArgumentException("Sensor cannot be null.");
        }
        return sensor.readValue();
    }

    // Tüm sensörlerin durumunu yazdırır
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

    // Reportable arayüzündeki metot: toplam sensör sayısını yazdırır
    @Override
    public void printSummary() {
        System.out.println("[Sensor Service] Total sensors: " + getAllSensors().size());
    }

    // Overriding: servis adını döndürür
    @Override
    public String toString() {
        return "Sensor Service";
    }
}
