
package SMARTGREEN.model.monitoring;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Report sınıfı, EventLog içerisinde tutulan uyarıları analiz eder.
 * Seradaki izleme faaliyetleri hakkında özet bilgiler oluşturur.
 */
public class Report {

    // Raporun oluşturulduğu andaki toplam uyarı sayısı.
    private final int totalAlerts;

    // Çözülmüş ve hâlâ müdahale bekleyen uyarıların sayısı.
    private final int resolvedAlerts;
    private final int unresolvedAlerts;

    // Uyarıları önem derecelerine göre gruplandırır.
    private final int criticalAlerts;
    private final int warningAlerts;

    // Raporun oluşturulduğu tarih ve saati saklar.
    private final LocalDateTime generatedAt;

    /**
     * EventLog içerisindeki uyarıları inceleyerek rapor oluşturur.
     * Rapor oluşturulduğu andaki sayısal bilgileri saklar.
     */
    public Report(EventLog eventLog) {

        // Geçersiz veya boş EventLog gönderilmesini engeller.
        if (eventLog == null) {
            throw new IllegalArgumentException("EventLog cannot be null.");
        }

        // Kayıtlı uyarıları alır ve toplam sayıyı belirler.
        List<Alert> alerts = eventLog.getAllAlerts();
        this.totalAlerts = alerts.size();

        // Sayaçları başlangıçta sıfırlar.
        int resolved = 0;
        int unresolved = 0;
        int critical = 0;
        int warning = 0;

        // Her uyarının durumunu ve önem derecesini inceler.
        for (Alert alert : alerts) {

            // Uyarının çözülme durumuna göre ilgili sayacı artırır.
            if (alert.isResolved()) {
                resolved++;
            } else {
                unresolved++;
            }

            // Uyarının önem derecesine göre ilgili sayacı artırır.
            if (alert.getSeverity() == Alert.Severity.CRITICAL) {
                critical++;
            } else if (alert.getSeverity() == Alert.Severity.WARNING) {
                warning++;
            }
        }

        // Hesaplanan sonuçları raporun alanlarına aktarır.
        this.resolvedAlerts = resolved;
        this.unresolvedAlerts = unresolved;
        this.criticalAlerts = critical;
        this.warningAlerts = warning;

        // Raporun oluşturulma zamanını kaydeder.
        this.generatedAt = LocalDateTime.now();
    }

    // Raporun toplam uyarı sayısını döndürür.
    public int getTotalAlerts() {
        return totalAlerts;
    }

    // Çözülmüş ve çözülmemiş uyarı sayılarını döndürür.
    public int getResolvedAlerts() {
        return resolvedAlerts;
    }

    public int getUnresolvedAlerts() {
        return unresolvedAlerts;
    }

    // Önem derecelerine göre uyarı sayılarını döndürür.
    public int getCriticalAlerts() {
        return criticalAlerts;
    }

    public int getWarningAlerts() {
        return warningAlerts;
    }

    // Raporun oluşturulma tarihini ve saatini döndürür.
    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    /**
     * Rapor bilgilerini okunabilir bir metne dönüştürür.
     * Konsol ekranında raporun kolayca görüntülenmesini sağlar.
     */
    @Override
    public String toString() {
        return "Greenhouse Monitoring Report\n" +
                "-----------------------------\n" +
                "Generated At: " + generatedAt + "\n" +
                "Total Alerts: " + totalAlerts + "\n" +
                "Resolved Alerts: " + resolvedAlerts + "\n" +
                "Unresolved Alerts: " + unresolvedAlerts + "\n" +
                "Critical Alerts: " + criticalAlerts + "\n" +
                "Warning Alerts: " + warningAlerts;
    }
}
