package SMARTGREEN.console;

import java.util.List;
import java.util.Objects;
import java.util.Scanner;

/**
 * SMARTGREEN projesi için metin tabanlı kullanıcı arayüzü.
 * Doğrudan domain sınıflarına değil, GreenhouseContext arayüzüne delege eder.
 */
public class ConsoleMenu {
    // Tek seferde başlatılan varsayılan simülasyon adım sayısı
    private static final int DEFAULT_SIMULATION_STEPS = 5;

    private final Scanner scanner;
    private final GreenhouseContext greenhouse;

    // Varsayılan System.in okuyucusu ile kurucu
    public ConsoleMenu(GreenhouseContext greenhouse) {
        this(greenhouse, new Scanner(System.in));
    }

    // Test edilebilirlik ve dış Scanner enjeksiyonu için kurucu
    public ConsoleMenu(GreenhouseContext greenhouse, Scanner scanner) {
        if (greenhouse == null) {
            throw new IllegalArgumentException("greenhouse null olamaz.");
        }
        this.greenhouse = greenhouse;
        this.scanner = Objects.requireNonNull(scanner, "scanner null olamaz.");
    }

    // Ana menü döngüsünü başlatır; 0 seçilene kadar devam eder
    public void start() {
        boolean running = true;

        while (running) {
            printMainMenu();
            int choice = readInt("Seçiminiz: ");

            switch (choice) {
                case 1 -> showStatus();
                case 2 -> manualActuatorMenu();
                case 3 -> checkThresholds();
                case 4 -> addGrowthRecordMenu();
                case 5 -> sensorMenu();
                case 6 -> simulationMenu();
                case 7 -> showReportAndEvents();
                case 8 -> greenhouse.printPlantControl();
                case 9 -> manualEnvironmentMenu();
                case 0 -> {
                    System.out.println("Konsol menüden çıkılıyor.");
                    running = false;
                }
                default -> System.out.println("Geçersiz seçim! 0-9 arası girin.");
            }
        }
    }

    private void printMainMenu() {
        System.out.println("\n=== SMARTGREEN CONSOLE MENU ===");
        System.out.println("1. Sera Durumunu Görüntüle");
        System.out.println("2. Aktüatör Kontrolü");
        System.out.println("3. Otomatik Eşik Kontrolü");
        System.out.println("4. Büyüme Kaydı Ekle");
        System.out.println("5. Sensörler (Listele / Oku)");
        System.out.println("6. Simülasyon (Başlat / Adım İlerlet)");
        System.out.println("7. Uyarılar ve Rapor");
        System.out.println("8. Bitki Listesi ve Değerleri");
        System.out.println("9. Manuel Sera Değerleri Gir");
        System.out.println("0. Çıkış");
        System.out.println("===============================");
    }

    // Güncel ortam verilerini ekrana basar
    private void showStatus() {
        System.out.println("\n--- Sera Durumu ---");
        System.out.printf("Sıcaklık      : %.2f °C%n", greenhouse.getTemperature());
        System.out.printf("Toprak Nemi   : %%%.2f%n", greenhouse.getSoilMoisture());
        System.out.printf("Işık          : %.2f%n", greenhouse.getLightLevel());
        System.out.printf("Havalandırma  : %.2f%n", greenhouse.getVentilationLevel());
    }

    // Aktüatör seçimi ve aç/kapat komutlarını doğrular
    private void manualActuatorMenu() {
        while (true) {
            System.out.println("\n--- Aktüatör Kontrolü ---");
            System.out.println("1. Isıtma (HeatingSystem)");
            System.out.println("2. Soğutma (CoolingSystem)");
            System.out.println("3. Sulama (IrrigationSystem)");
            System.out.println("4. Aydınlatma (LightingSystem)");
            System.out.println("5. Havalandırma (VentilationSystem)");
            System.out.println("0. Geri");

            int choice = readInt("Seçiminiz: ");
            if (choice == 0) {
                return;
            }
            if (choice < 1 || choice > 5) {
                System.out.println("Geçersiz seçim! 0-5 arası girin.");
                continue;
            }

            // 1 ve 2 dışındaki değerler kapatma sayılmaz, tekrar sorulur
            int action = readInt("1 - Aç | 2 - Kapat: ");
            if (action != 1 && action != 2) {
                System.out.println("Geçersiz seçim! Sadece 1 (Aç) veya 2 (Kapat) girin.");
                continue;
            }

            greenhouse.setActuator(choice, action == 1);
        }
    }

    // Kullanıcıdan tüm sera ortam değerlerini manuel alır
    private void manualEnvironmentMenu() {
        System.out.println("\n--- Manuel Sera Değerleri ---");
        double temp = readDouble("Sıcaklık (°C): ");
        double humidity = readDouble("Hava nemi (%): ");
        double soil = readDouble("Toprak nemi (%): ");
        double light = readDouble("Işık seviyesi: ");
        double vent = readDouble("Havalandırma: ");
        greenhouse.setEnvironmentValues(temp, humidity, soil, light, vent);
        showStatus();
    }

    private void checkThresholds() {
        System.out.println("\nEşik değerleri kontrol ediliyor...");
        greenhouse.evaluateThresholds();
    }

    private void addGrowthRecordMenu() {
        double heightCm = readDouble("Bitki boyu (cm): ");
        greenhouse.addGrowthRecord(heightCm);
    }

    // Sensör listeleme ve anlık okuma alt menüsü
    private void sensorMenu() {
        System.out.println("\n--- Sensör İşlemleri ---");
        System.out.println("1. Sensörleri Listele");
        System.out.println("2. Sensörleri Şimdi Oku");
        int sub = readInt("Seçiminiz: ");

        switch (sub) {
            case 1 -> {
                List<String> list = greenhouse.listSensors();
                if (list == null || list.isEmpty()) {
                    System.out.println("Kayıtlı sensör bulunamadı.");
                } else {
                    list.forEach(System.out::println);
                }
            }
            case 2 -> {
                greenhouse.readAllSensors();
                showStatus();
            }
            default -> System.out.println("Geçersiz seçim! 1 veya 2 girin.");
        }
    }

    // Çoklu veya tek adımlı simülasyon alt menüsü
    private void simulationMenu() {
        System.out.println("\n--- Simülasyon ---");
        System.out.println("1. Simülasyonu Başlat (" + DEFAULT_SIMULATION_STEPS + " adım)");
        System.out.println("2. Tek Adım İlerlet");
        int sub = readInt("Seçiminiz: ");

        switch (sub) {
            case 1 -> greenhouse.startSimulation(DEFAULT_SIMULATION_STEPS);
            case 2 -> greenhouse.stepSimulation();
            default -> System.out.println("Geçersiz seçim! 1 veya 2 girin.");
        }
    }

    // Olay kayıtlarını ve özet raporu listeler
    private void showReportAndEvents() {
        System.out.println("\n--- Uyarılar ve Rapor ---");
        List<String> logs = greenhouse.getEventLogs();
        if (logs == null || logs.isEmpty()) {
            System.out.println("Henüz kayıtlı uyarı veya olay yok.");
        } else {
            for (String log : logs) {
                System.out.println("- " + log);
            }
        }
        String report = greenhouse.buildReport();
        if (report != null && !report.isBlank()) {
            System.out.println(report);
        }
    }

    // EOF durumunda güvenli çıkış için 0 döndüren tam sayı okuyucu
    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return 0;
            }
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Geçerli tam sayı girin.");
            }
        }
    }

    // Virgül ve nokta ayıracını destekleyen ondalık okuyucu
    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return 0.0;
            }
            String line = scanner.nextLine().trim().replace(',', '.');
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("Geçerli sayı girin.");
            }
        }
    }

    // Konsol menüsünün sera modeli ve servislerle haberleşme sözleşmesi
    public interface GreenhouseContext {
        double getTemperature();
        double getSoilMoisture();
        double getLightLevel();
        double getVentilationLevel();
        void setActuator(int actuatorId, boolean turnOn);
        void setEnvironmentValues(double temp, double humidity, double soil, double light, double vent);
        void evaluateThresholds();
        void addGrowthRecord(double heightCm);

        List<String> listSensors();
        void readAllSensors();
        void startSimulation(int steps);
        void stepSimulation();
        List<String> getEventLogs();
        String buildReport();
        void printPlantControl();
    }
}