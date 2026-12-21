package SMARTGREEN.console; // Bu dosyanın ayrı konsol paketinde olduğunu belirtir

import java.util.Scanner; // Klavyeden (System.in) satır bazlı veri okumak için

public class ConsoleMenu {
    private final Scanner scanner; // Menü boyunca ortak kullanılacak girdi okuyucu
    private final GreenhouseContext greenhouse; // Sera çekirdeğine bağlı arayüz (bağımlılık enjeksiyonu)

    // Dışarıdan GreenhouseContext implementasyonu alarak menüyü başlatır
    public ConsoleMenu(GreenhouseContext greenhouse) {
        this.scanner = new Scanner(System.in); // Standart giriş akışına bağlanır
        this.greenhouse = greenhouse; // Sera verisi ve kontrol metotları saklanır
    }

    // Ana menü döngüsünü başlatır; kullanıcı 0 girene kadar çalışır
    public void start() {
        boolean running = true; // Döngü kontrol bayrağı

        while (running) {
            printMainMenu(); // Seçenekleri ekrana basar
            int choice = readInt("Seçiminiz: "); // Hata yakalamalı tam sayı okur

            // Java switch ifadesi: her kolda otomatik break davranışı vardır
            switch (choice) {
                case 1 -> showStatus(); // Sensör ve sera değerlerini gösterir
                case 2 -> manualActuatorMenu(); // Alt menüye (aktüatör kontrolüne) geçer
                case 3 -> checkThresholds(); // Otomatik eşik kontrolünü tetikler
                case 4 -> addGrowthRecordMenu(); // Yeni bitki boyu kaydı alır
                case 0 -> {
                    System.out.println("Konsol menüden çıkılıyor.");
                    running = false; // while döngüsünü sonlandırır
                }
                default -> System.out.println("Geçersiz seçim! 0-4 arası girin.");
            }
        }
    }

    // Ana menü metinlerini biçimlendirip yazdırır
    private void printMainMenu() {
        System.out.println("\n=== SMARTGREEN CONSOLE MENU ===");
        System.out.println("1. Sera Durumunu Görüntüle");
        System.out.println("2. Aktüatör Kontrolü");
        System.out.println("3. Otomatik Eşik Kontrolü");
        System.out.println("4. Büyüme Kaydı Ekle");
        System.out.println("0. Çıkış");
        System.out.println("===============================");
    }

    // GreenhouseContext üzerinden güncel ortam verilerini okur ve ekrana basar
    private void showStatus() {
        System.out.println("\n--- Sera Durumu ---");
        System.out.println("Sıcaklık: " + greenhouse.getTemperature() + " °C"); // Ortam sıcaklığı
        System.out.println("Toprak Nemi: %" + greenhouse.getSoilMoisture()); // Nem yüzdesi
        System.out.println("Işık: " + greenhouse.getLightLevel()); // Aydınlık seviyesi
        System.out.println("Havalandırma: " + greenhouse.getVentilationLevel()); // Havalandırma/CO2 durumu
    }

    // Aktüatörleri (ısıtma, soğutma, sulama, aydınlatma, havalandırma) manuel açıp kapatır
    private void manualActuatorMenu() {
        while (true) { // 0 seçilene kadar alt menüde kalır
            System.out.println("\n--- Aktüatör Kontrolü ---");
            System.out.println("1. Isıtma (HeatingSystem)");
            System.out.println("2. Soğutma (CoolingSystem)");
            System.out.println("3. Sulama (IrrigationSystem)");
            System.out.println("4. Aydınlatma (LightingSystem)");
            System.out.println("5. Havalandırma (VentilationSystem)");
            System.out.println("0. Geri");

            int choice = readInt("Seçiminiz: ");
            if (choice == 0) return; // Ana menüye geri döner
            if (choice < 1 || choice > 5) { // Geçersiz aralık kontrolü
                System.out.println("Geçersiz seçim!");
                continue; // Döngünün başına döner
            }

            boolean turnOn = readInt("1 - Aç | 2 - Kapat: ") == 1; // 1 ise true (aç), diğerinde false (kapat)
            greenhouse.setActuator(choice, turnOn); // Seçilen aktüatör ID'sini ve durumunu iletir
        }
    }

    // Eşik değerlerine göre otomatik karar mekanizmasını çalıştırır
    private void checkThresholds() {
        System.out.println("\nEşik değerleri kontrol ediliyor...");
        greenhouse.evaluateThresholds(); // Sera sınıfındaki eşik kontrol metodunu çağırır
    }

    // Kullanıcıdan bitki boyu alıp büyüme kaydı olarak ekler
    private void addGrowthRecordMenu() {
        double heightCm = readDouble("Bitki boyu (cm): "); // Ondalıklı boy değeri
        greenhouse.addGrowthRecord(heightCm); // Kaydı sera/bitki tarafına gönderir
    }

    // Harf veya boş girişte exception fırlatmadan geçerli int döndürür
    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim(); // Satır sonu (\n) sorununu önlemek için nextLine
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Geçerli tam sayı girin.");
            }
        }
    }

    // Harf veya boş girişte exception fırlatmadan geçerli double döndürür
    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("Geçerli sayı girin.");
            }
        }
    }

    // Konsol menünün gerçek Greenhouse sınıfından beklediği metot sözleşmesi
    public interface GreenhouseContext {
        double getTemperature(); // Sıcaklık okuma
        double getSoilMoisture(); // Toprak nemi okuma
        double getLightLevel(); // Işık seviyesi okuma
        double getVentilationLevel(); // Havalandırma seviyesi okuma
        void setActuator(int actuatorId, boolean turnOn); // Aktüatör aç/kapat
        void evaluateThresholds(); // Otomatik eşik kontrolü
        void addGrowthRecord(double heightCm); // Büyüme kaydı ekleme
    }
}