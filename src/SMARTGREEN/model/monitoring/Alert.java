
package SMARTGREEN.model.monitoring;

import SMARTGREEN.model.sensor.Sensor;
import java.time.LocalDateTime;

/**
 * Alert sınıfı, sera içerisindeki sensörlerin güvenli aralık dışındaki
 * ölçümlerini temsil eder. Her uyarı, ilgili sensörün bilgilerini,
 * ölçüm değerini, önem derecesini ve oluşturulma zamanını saklar.
 */
public class Alert {

    // Uyarının ne kadar önemli olduğunu belirten sabit değerlerdir.
    // WARNING normal uyarıyı, CRITICAL ise kritik seviyedeki uyarıyı ifade eder.
    public enum Severity {
        WARNING, CRITICAL
    }

    // Uyarının hangi sensörden kaynaklandığını belirten bilgiler.
    private final String sensorId;
    private final String sensorName;
    private final String location;
    private final String unit;

    // Sensörün ölçüm anındaki değeri ve izin verilen güvenli aralık.
    private final double currentValue;
    private final double minSafeValue;
    private final double maxSafeValue;

    // Uyarının mesajı, önem derecesi ve oluşturulma zamanı.
    private final String message;
    private final Severity severity;
    private final LocalDateTime createdAt;

    // Uyarının daha sonra çözülüp çözülmediğini takip eder.
    private boolean resolved;

    /**
     * Sensor nesnesinden gerekli bilgileri alarak yeni bir Alert oluşturur.
     * Böylece uyarı, oluşturulduğu andaki sensör değerini saklar.
     */
    public Alert(Sensor sensor, double minSafeValue,
                 double maxSafeValue, Severity severity) {

        // Sensör nesnesinin boş gönderilmesini ve geçersiz aralıkları engeller.
        if (sensor == null || severity == null) {
            throw new IllegalArgumentException("Sensor and severity cannot be null.");
        }
        if (minSafeValue > maxSafeValue) {
            throw new IllegalArgumentException("Minimum value cannot exceed maximum value.");
        }

        // Sensörün kimlik, ad, konum ve ölçüm birimi bilgilerini alır.
        this.sensorId = sensor.getId();
        this.sensorName = sensor.getName();
        this.location = sensor.getLocation();
        this.unit = sensor.getUnit();

        // Sensörün mevcut ölçümünü ve güvenli değer sınırlarını kaydeder.
        this.currentValue = sensor.getCurrentValue();
        this.minSafeValue = minSafeValue;
        this.maxSafeValue = maxSafeValue;

        // Uyarının önem derecesini ve oluşturulduğu zamanı belirler.
        this.severity = severity;
        this.createdAt = LocalDateTime.now();

        // Yeni oluşturulan uyarı henüz çözülmemiş olarak kabul edilir.
        this.resolved = false;

        // Ölçümün güvenli aralığa göre durumunu açıklayan mesajı hazırlar.
        this.message = createMessage();
    }

    /**
     * Sensörün ölçümünü güvenli aralıkla karşılaştırır.
     * Değer alt sınırın altındaysa veya üst sınırı aşıyorsa açıklama üretir.
     */
    private String createMessage() {

        if (currentValue < minSafeValue) {
            return sensorName + " is below the safe limit! Current: "
                    + currentValue + " " + unit;
        }

        if (currentValue > maxSafeValue) {
            return sensorName + " is above the safe limit! Current: "
                    + currentValue + " " + unit;
        }

        // Bu durum normalde yalnızca güvenli aralıkta Alert oluşturulursa gerçekleşir.
        return "Sensor value is within the safe range.";
    }

    // Uyarının giderildiğini belirtir; diğer sensör bilgilerini değiştirmez.
    public void resolve() {
        this.resolved = true;
    }

    // Sensörün kimlik ve tanımlama bilgilerini dışarıya güvenli şekilde sunar.
    public String getSensorId() { return sensorId; }
    public String getSensorName() { return sensorName; }
    public String getLocation() { return location; }
    public String getUnit() { return unit; }

    // Ölçüm değerini ve izin verilen güvenli sınırları döndürür.
    public double getCurrentValue() { return currentValue; }
    public double getMinSafeValue() { return minSafeValue; }
    public double getMaxSafeValue() { return maxSafeValue; }

    // Uyarının açıklamasını ve önem derecesini döndürür.
    public String getMessage() { return message; }
    public Severity getSeverity() { return severity; }

    // Uyarının oluşturulma zamanını ve çözülme durumunu bildirir.
    public LocalDateTime getCreatedAt() { return createdAt; }
    public boolean isResolved() { return resolved; }

    /**
     * Alert nesnesinin bilgilerini okunabilir bir metne dönüştürür.
     * Özellikle konsolda uyarıları görüntülerken kullanışlıdır.
     */
    @Override
    public String toString() {
        return "Alert{" +
                "sensorName='" + sensorName + '\'' +
                ", currentValue=" + currentValue +
                ", severity=" + severity +
                ", message='" + message + '\'' +
                ", resolved=" + resolved +
                ", createdAt=" + createdAt +
                '}';
    }
}
