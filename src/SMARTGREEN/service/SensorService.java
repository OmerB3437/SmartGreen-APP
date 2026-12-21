package SMARTGREEN.service;

import SMARTGREEN.model.sensor.Sensor;
import SMARTGREEN.repository.SensorRepository;

import java.util.List;

/**
 * SensorService, sensörlerle ilgili tüm işlemleri yapar (ekleme, bulma, okuma).
 * Konsol menüsü ile SensorRepository arasında köprü görevi görür,
 * böylece menü repository'ye doğrudan erişmez.
 */

public class SensorService {

    // Sensörlerin saklandığı yer (kapsülleme: private alan)
    private final SensorRepository sensorRepository;

    /**
     * Servisi, kullanacağı repository ile oluşturur.
     * @param sensorRepository sensörlerin saklandığı depo
     */
    public SensorService(SensorRepository sensorRepository) {
        this.sensorRepository = sensorRepository;
    }

    /**
     * Sisteme yeni bir sensör ekler.
     * @param sensor eklenecek sensör
     * @throws IllegalArgumentException sensör null ise
     */
    public void addSensor(Sensor sensor) {
        if (sensor == null) {
            throw new IllegalArgumentException("Sensor cannot be null.");
        }
        sensorRepository.addSensor(sensor);
    }

    /**
     * Sistemdeki tüm sensörleri döndürür.
     * @return sensör listesi
     */
    public List<Sensor> getAllSensors() {
        return sensorRepository.getAllSensors();
    }

    /**
     * Sensörü ismine göre bulur.
     * @param name sensör adı
     * @return bulunan sensör
     * @throws IllegalArgumentException bu isimde sensör yoksa
     */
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

    /**
     * Sensörden ismine göre yeni bir ölçüm alır.
     * @param name sensör adı
     * @return yeni ölçülen değer
     */
    public double readSensor(String name) {
        return readSensor(findSensor(name));
    }

    /**
     * Aşırı yüklenmiş (overloading) versiyon: sensörden yeni bir ölçüm alır.
     * Çok biçimlilik (polymorphism): readValue(), her sensör tipinin (Sıcaklık, Nem...)
     * kendi calculateNextValue() metodunu çalıştırır.
     * @param sensor okunacak sensör
     * @return yeni ölçülen değer
     */
    public double readSensor(Sensor sensor) {
        if (sensor == null) {
            throw new IllegalArgumentException("Sensor cannot be null.");
        }
        return sensor.readValue();
    }

    /**
     * Tüm sensörlerin güncel durumunu konsola yazdırır.
     * Sensor sınıfındaki toString() metodunu kullanır (değeri değiştirmez).
     */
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

    //Servisin kısa özetini konsola yazdırır.
     
    public void printSummary() {
        System.out.println("[Sensor Service] Total sensors: " + getAllSensors().size());
    }

    //  Nesne yazdırıldığında servis adını gösterir.
   //  Object sınıfındaki toString() metodunu ezer (overriding).
   //   @return servis adı
     
    @Override
    public String toString() {
        return "Sensor Service";
    }
}
