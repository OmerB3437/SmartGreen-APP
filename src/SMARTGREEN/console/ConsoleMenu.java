package SMARTGREEN.console; // Bu dosyanın ayrı konsol paketinde olduğunu belirtir

import java.util.List;
import java.util.Scanner; // Klavyeden (System.in) satır bazlı veri okumak için

public class ConsoleMenu {
    private final Scanner scanner; // Menü boyunca ortak kullanılacak girdi okuyucu
    private final GreenhouseContext greenhouse; // Sera çekirdeğine bağlı arayüz (bağımlılık enjeksiyonu)

    // Dışarıdan GreenhouseContext implementasyonu alarak menüyü başlatır
    public ConsoleMenu(GreenhouseContext greenhouse) {
        if (greenhouse == null) {
            throw new IllegalArgumentException("greenhouse null olamaz.");
        }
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
                case 5 -> sensorMenu(); // Sensör listeleme / okuma
                case 6 -> simulationMenu(); // Simülasyon başlatma / adım ilerletme
                case 7 -> showReportAndEvents(); // Uyarılar ve rapor
                case 0 -> {
                    System.out.println("Konsol menüden çıkılıyor.");
                    running = false; // while döngüsünü sonlandırır
                }
                default -> System.out.println("Geçersiz seçim! 0-7 arası girin.");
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
        System.out.println("5. Sensörler (Listele / Oku)");
        System.out.println("6. Simülasyon (Başlat / Adım İlerlet)");
        System.out.println("7. Uyarılar ve Rapor");
        System.out.println("0. Çıkış");
        System.out.println("===============================");
    }

    // GreenhouseContext üzerinden güncel ortam verilerini okur ve ekrana basar
    private void showStatus() {
        System.out.println("\n--- Sera Durumu ---");
        System.out.println("Sıcaklık: " + greenhouse.getTemperature() + " °C");
        System.out.println("Toprak Nemi: %" + greenhouse.getSoilMoisture());
        System.out.println("Işık: " + greenhouse.getLightLevel());
        System.out.println("Havalandırma: " + greenhouse.getVentilationLevel());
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

            int action = readInt("1 - Aç | 2 - Kapat: ");
            boolean turnOn;
            if (action == 1) {
                turnOn = true;
            } else if (action == 2) {
                turnOn = false;
            } else {
                System.out.println("Geçersiz seçim! Sadece 1 (Aç) veya 2 (Kapat) girin.");
                continue;
            }

            greenhouse.setActuator(choice, turnOn); // Seçilen aktüatör ID'sini ve durumunu iletir
        }
    }

    // Eşik değerlerine göre otomatik karar mekanizmasını çalıştırır
    private void checkThresholds() {
        System.out.println("\nEşik değerleri kontrol ediliyor...");
        greenhouse.evaluateThresholds();
    }

    // Kullanıcıdan bitki boyu alıp büyüme kaydı olarak ekler
    private void addGrowthRecordMenu() {
        double heightCm = readDouble("Bitki boyu (cm): ");
        greenhouse.addGrowthRecord(heightCm);
    }

    // Sensör listeleme ve okuma alt menüsü
    private void sensorMenu() {
        System.out.println("\n--- Sensör İşlemleri ---");
        System.out.println("1. Sensörleri Listele");
        System.out.println("2. Sensörleri Şimdi Oku");
        int sub = readInt("Seçiminiz: ");

        if (sub == 1) {
            List<String> list = greenhouse.listSensors();
            if (list.isEmpty()) {
                System.out.println("Kayıtlı sensör bulunamadı.");
            } else {
                list.forEach(System.out::println);
            }
        } else if (sub == 2) {
            greenhouse.readAllSensors();
            showStatus();
        } else {
            System.out.println("Geçersiz seçim!");
        }
    }

    // Simülasyon başlatma ve adım ilerletme alt menüsü
    private void simulationMenu() {
        System.out.println("\n--- Simülasyon ---");
        System.out.println("1. Simülasyonu Başlat (5 adım)");
        System.out.println("2. Tek Adım İlerlet");
        int sub = readInt("Seçiminiz: ");

        if (sub == 1) {
            greenhouse.startSimulation(5);
        } else if (sub == 2) {
            greenhouse.stepSimulation();
        } else {
            System.out.println("Geçersiz seçim!");
        }
    }

    // Uyarı kayıtları ve özet raporu yazdırır
    private void showReportAndEvents() {
        System.out.println("\n--- Uyarılar ve Rapor ---");
        List<String> logs = greenhouse.getEventLogs();
        if (logs.isEmpty()) {
            System.out.println("Henüz kayıtlı uyarı veya olay yok.");
        } else {
            for (String log : logs) {
                System.out.println("- " + log);
            }
        }
        System.out.println(greenhouse.buildReport());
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

    // Konsol menünün gerçek Greenhouse / adaptör sınıfından beklediği metot sözleşmesi
    public interface GreenhouseContext {
        double getTemperature();
        double getSoilMoisture();
        double getLightLevel();
        double getVentilationLevel();
        void setActuator(int actuatorId, boolean turnOn);
        void evaluateThresholds();
        void addGrowthRecord(double heightCm);

        // Yeni eklenen bağlantılar (ayrı sınıf yokken adaptör/Greenhouse içinde karşılanır)
        List<String> listSensors();
        void readAllSensors();
        void startSimulation(int steps);
        void stepSimulation();
        List<String> getEventLogs();
        String buildReport();
    }
}