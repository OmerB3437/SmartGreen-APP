
package SMARTGREEN.model.monitoring;

import java.util.ArrayList;
import java.util.List;

/**
 * EventLog sınıfı, akıllı serada meydana gelen uyarıları kayıt altında tutar.
 * Böylece geçmiş olaylar incelenebilir ve çözülmemiş uyarılar takip edilebilir.
 */
public class EventLog {

    // Serada oluşturulan tüm Alert nesnelerini saklayan listedir.
    private final List<Alert> alerts = new ArrayList<>();

    /**
     * Yeni bir uyarıyı olay kayıt listesine ekler.
     * Null değerlerin listeye eklenmesini engelleyerek veri bütünlüğünü korur.
     */
    public void addAlert(Alert alert) {
        if (alert == null) {
            throw new IllegalArgumentException("Alert cannot be null.");
        }

        alerts.add(alert);
    }

    /**
     * Kayıtlı bütün uyarıları döndürür.
     * Yeni bir liste oluşturarak iç listenin dışarıdan değiştirilmesini önler.
     */
    public List<Alert> getAllAlerts() {
        return new ArrayList<>(alerts);
    }

    /**
     * Henüz çözülmemiş uyarıları bulur.
     * Böylece sistem yalnızca müdahale gerektiren olayları gösterebilir.
     */
    public List<Alert> getUnresolvedAlerts() {
        List<Alert> unresolvedAlerts = new ArrayList<>();

        for (Alert alert : alerts) {
            if (!alert.isResolved()) {
                unresolvedAlerts.add(alert);
            }
        }

        return unresolvedAlerts;
    }

    // Kayıt altında bulunan toplam uyarı sayısını döndürür.
    public int getAlertCount() {
        return alerts.size();
    }

    /**
     * Çözülmüş uyarıları kayıt listesinden temizler.
     * Henüz çözülmemiş uyarılar listede kalmaya devam eder.
     */
    public void clearResolvedAlerts() {
        alerts.removeIf(Alert::isResolved);
    }

    /**
     * EventLog nesnesini okunabilir biçimde gösterir.
     * Toplam ve çözülmemiş uyarı sayılarını birlikte sunar.
     */
    @Override
    public String toString() {
        return "EventLog{" +
                "totalAlerts=" + alerts.size() +
                ", unresolvedAlerts=" + getUnresolvedAlerts().size() +
                '}';
    }
}
