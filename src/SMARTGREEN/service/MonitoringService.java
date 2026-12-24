package SMARTGREEN.service;

import SMARTGREEN.model.sensor.Sensor;

import java.util.ArrayList;
import java.util.List;

/**
 * MonitoringService, sensör değerlerini kontrol eder ve bir değer
 * güvenli aralığın dışına çıktığında uyarı oluşturur.
 */
public class MonitoringService {

    // Sensör değerlerini okumak için kullanılır
    private final SensorService sensorService;

    // Şimdiye kadar oluşturulan tüm uyarılar
    private final List<String> warnings = new ArrayList<>();

    /**
     * İzleme servisini oluşturur.
     * @param sensorService sensörleri okumak için kullanılan servis
     */
    public MonitoringService(SensorService sensorService) {
        this.sensorService = sensorService;
    }

       /**
     * Sensörü ID ile bulur ve son değerini kontrol eder.
     * @param sensorId kontrol edilecek sensörün ID'si
     * @param min en düşük güvenli değer
     * @param max en yüksek güvenli değer
     * @return değer güvenliyse true, değilse false
     */
    public boolean checkSensor(String sensorId, double min, double max) {
        return checkSensor(sensorService.findSensor(sensorId), min, max);
    }

    /**
     * Aşırı yüklenmiş (overloading) versiyon: sensör nesnesini doğrudan kontrol eder.
     * Yeni ölçüm almaz, sadece son değere bakar (getCurrentValue).
     * Değer aralık dışındaysa uyarı kaydedilir ve ekrana yazdırılır.
     */
    public boolean checkSensor(Sensor sensor, double min, double max) {
        if (sensor == null) {
            throw new IllegalArgumentException("Sensor cannot be null.");
        }
        if (min > max) {
            throw new IllegalArgumentException("min cannot be greater than max.");
        }
        double value = sensor.getCurrentValue();
        if (value < min || value > max) {
            String warning = String.format("WARNING: %s = %.2f %s (safe range: %.1f - %.1f)",
                    sensor.getName(), value, sensor.getUnit(), min, max);
            warnings.add(warning);
            System.out.println(warning);
            return false;
        }
        return true;
    }
    /**
     * Tüm uyarıların bir kopyasını döndürür (orijinal liste değiştirilemesin diye).
     * @return uyarı mesajları listesi
     */
    public List<String> getWarnings() {
        return new ArrayList<>(warnings);
    }

    /**
     * Tüm uyarıları konsola yazdırır.
     */
    public void printWarnings() {
        if (warnings.isEmpty()) {
            System.out.println("No warnings. Everything is OK.");
            return;
        }
        for (String warning : warnings) {
            System.out.println(warning);
        }
    }

    /**
     * Kayıtlı tüm uyarıları siler.
     */
    public void clearWarnings() {
        warnings.clear();
    }

    /**
     * Servisin kısa özetini konsola yazdırır.
     */
    public void printSummary() {
        System.out.println("[Monitoring Service] Total warnings: " + warnings.size());
    }

    /**
     * Nesne yazdırıldığında servis adını gösterir.
     * Object sınıfındaki toString() metodunu ezer (overriding).
     * @return servis adı
     */
    @Override
    public String toString() {
        return "Monitoring Service";
    }
}
