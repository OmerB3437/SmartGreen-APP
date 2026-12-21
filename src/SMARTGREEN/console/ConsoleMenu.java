package SMARTGREEN.console;

import SMARTGREEN.model.actuator.CoolingSystem;
import SMARTGREEN.model.actuator.HeatingSystem;
import SMARTGREEN.model.actuator.IrrigationSystem;
import SMARTGREEN.model.actuator.LightingSystem;
import SMARTGREEN.model.actuator.VentilationSystem;
import SMARTGREEN.model.greenhouse.Greenhouse;
import SMARTGREEN.model.plant.Cucumber;
import SMARTGREEN.model.plant.Lettuce;
import SMARTGREEN.model.plant.Pepper;
import SMARTGREEN.model.plant.Plant;
import SMARTGREEN.model.plant.Tomato;
import SMARTGREEN.model.sensor.HumiditySensor;
import SMARTGREEN.model.sensor.LightSensor;
import SMARTGREEN.model.sensor.Sensor;
import SMARTGREEN.model.sensor.SoilMoistureSensor;
import SMARTGREEN.model.sensor.TemperatureSensor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

/**
 * SMARTGREEN projesi için metin tabanlı kullanıcı arayüzü ve konsol giriş noktası.
 */
public class ConsoleMenu {
    private static final int DEFAULT_SIMULATION_STEPS = 5;

    private final Scanner scanner;
    private final GreenhouseContext greenhouse;

    public ConsoleMenu(GreenhouseContext greenhouse) {
        this(greenhouse, new Scanner(System.in));
    }

    public ConsoleMenu(GreenhouseContext greenhouse, Scanner scanner) {
        if (greenhouse == null) {
            throw new IllegalArgumentException("greenhouse null olamaz.");
        }
        this.greenhouse = greenhouse;
        this.scanner = Objects.requireNonNull(scanner, "scanner null olamaz.");
    }

    public static void main(String[] args) {
        Greenhouse greenhouse = new Greenhouse();

        Sensor tempSensor = new TemperatureSensor("T-01", "Sera Sıcaklık", "Bölge A");
        Sensor humiditySensor = new HumiditySensor("H-01", "Sera Nem", "Bölge A");
        Sensor soilSensor = new SoilMoistureSensor("S-01", "Toprak Nem", "Bölge A");
        Sensor lightSensor = new LightSensor("L-01", "Sera Işık", "Bölge A");
        List<Sensor> sensors = List.of(tempSensor, humiditySensor, soilSensor, lightSensor);

        HeatingSystem heater = new HeatingSystem("HEAT-01", false, 1.5);
        CoolingSystem cooler = new CoolingSystem("COOL-01", false, 2.0);
        IrrigationSystem watering = new IrrigationSystem("WATER-01", false, 3.0);
        LightingSystem lighting = new LightingSystem("LIGHT-01", false, 2.5);
        VentilationSystem ventilation = new VentilationSystem("VENTILATION-01", false, 4.0);

        List<String> eventLogs = new ArrayList<>();
        List<Double> growthRecords = new ArrayList<>();

        GreenhouseContext context = new GreenhouseContext() {
            @Override
            public double getTemperature() {
                return greenhouse.temperature;
            }

            @Override
            public double getHumidity() {
                return greenhouse.humidity;
            }

            @Override
            public double getSoilMoisture() {
                return greenhouse.soilMoisture;
            }

            @Override
            public double getLightLevel() {
                return greenhouse.lightLevel;
            }

            @Override
            public double getVentilationLevel() {
                return greenhouse.ventilationLevel;
            }

            @Override
            public void setActuator(int actuatorId, boolean turnOn) {
                String name;
                switch (actuatorId) {
                    case 1 -> {
                        name = "HeatingSystem";
                        if (turnOn) { heater.turnOn(); heater.applyEffect(greenhouse); } else { heater.turnOff(); }
                    }
                    case 2 -> {
                        name = "CoolingSystem";
                        if (turnOn) { cooler.turnOn(); cooler.applyEffect(greenhouse); } else { cooler.turnOff(); }
                    }
                    case 3 -> {
                        name = "IrrigationSystem";
                        if (turnOn) { watering.turnOn(); watering.applyEffect(greenhouse); } else { watering.turnOff(); }
                    }
                    case 4 -> {
                        name = "LightingSystem";
                        if (turnOn) { lighting.turnOn(); lighting.applyEffect(greenhouse); } else { lighting.turnOff(); }
                    }
                    case 5 -> {
                        name = "VentilationSystem";
                        if (turnOn) { ventilation.turnOn(); ventilation.applyEffect(greenhouse); } else { ventilation.turnOff(); }
                    }
                    default -> {
                        System.out.println("Bilinmeyen aktüatör ID: " + actuatorId);
                        return;
                    }
                }
                String msg = name + " (#" + actuatorId + ") -> " + (turnOn ? "AÇIK" : "KAPALI");
                eventLogs.add(msg);
                System.out.println(msg);
            }

            @Override
            public void setEnvironmentValues(double temp, double humidity, double soil, double light, double vent) {
                greenhouse.temperature = temp;
                greenhouse.humidity = humidity;
                greenhouse.soilMoisture = soil;
                greenhouse.lightLevel = light;
                greenhouse.ventilationLevel = vent;
                log(String.format("Manuel değerler girildi -> T: %.2f°C, H: %.2f%%, S: %.2f%%, L: %.2f, V: %.2f",
                        temp, humidity, soil, light, vent));
            }

            @Override
            public void evaluateThresholds() {
                if (greenhouse.temperature >= 15.0 && greenhouse.temperature <= 30.0) {
                    if (heater.isOn()) heater.turnOff();
                    if (cooler.isOn()) cooler.turnOff();
                    log("Sıcaklık güvenli aralıkta.");
                } else if (greenhouse.temperature > 30.0) {
                    cooler.turnOn();
                    cooler.applyEffect(greenhouse);
                    log("UYARI: Sıcaklık yüksek, soğutma uygulandı.");
                } else {
                    heater.turnOn();
                    heater.applyEffect(greenhouse);
                    log("UYARI: Sıcaklık düşük, ısıtma uygulandı.");
                }

                if (greenhouse.soilMoisture >= 30.0 && greenhouse.soilMoisture <= 70.0) {
                    if (watering.isOn()) watering.turnOff();
                    log("Toprak nemi yeterli.");
                } else if (greenhouse.soilMoisture > 70.0) {
                    log("UYARI: Toprak nemi fazla.");
                } else {
                    watering.turnOn();
                    watering.applyEffect(greenhouse);
                    log("UYARI: Toprak nemi az, sulama uygulandı.");
                }

                if (greenhouse.lightLevel >= 300.0 && greenhouse.lightLevel <= 500.0) {
                    lighting.turnOff();
                    log("Işık seviyesi yeterli.");
                } else if (greenhouse.lightLevel < 300.0) {
                    lighting.turnOn();
                    lighting.applyEffect(greenhouse);
                    log("UYARI: Işık az, aydınlatma uygulandı.");
                } else {
                    lighting.turnOff();
                    log("UYARI: Işık fazla.");
                }

                if (greenhouse.ventilationLevel >= 10.0 && greenhouse.ventilationLevel <= 50.0) {
                    ventilation.turnOff();
                    log("Havalandırma yeterli.");
                } else if (greenhouse.ventilationLevel < 10.0) {
                    ventilation.turnOn();
                    ventilation.applyEffect(greenhouse);
                    log("UYARI: Havalandırma az, çalıştırıldı.");
                } else {
                    ventilation.turnOff();
                    log("UYARI: Havalandırma fazla.");
                }
            }

            @Override
            public void addGrowthRecord(double heightCm) {
                if (heightCm < 0) {
                    System.out.println("Bitki boyu negatif olamaz.");
                    return;
                }
                growthRecords.add(heightCm);
                log("Kayıt eklendi: " + heightCm + " cm");
            }

            @Override
            public List<String> listSensors() {
                List<String> out = new ArrayList<>();
                for (Sensor s : sensors) {
                    out.add(String.format("%s (%s): %.2f %s",
                            s.getName(), s.getLocation(), s.getCurrentValue(), s.getUnit()));
                }
                return out;
            }

            @Override
            public void readAllSensors() {
                for (Sensor sensor : sensors) {
                    sensor.readValue();
                    System.out.printf("%-15s : %.2f %s%n",
                            sensor.getName(), sensor.getCurrentValue(), sensor.getUnit());
                }
                greenhouse.temperature = tempSensor.getCurrentValue();
                greenhouse.humidity = humiditySensor.getCurrentValue();
                greenhouse.soilMoisture = soilSensor.getCurrentValue();
                greenhouse.lightLevel = lightSensor.getCurrentValue();
                log("Sensörler okundu ve Greenhouse güncellendi.");
            }

            @Override
            public void startSimulation(int steps) {
                for (int i = 0; i < steps; i++) {
                    stepSimulation();
                }
            }

            @Override
            public void stepSimulation() {
                greenhouse.stepCount++;
                System.out.println("=== ADIM " + greenhouse.stepCount + " ===");
                if (greenhouse.stepCount == 3) {
                    System.out.println(">> [MÜDAHALE] Sulama sistemi çalıştı! Toprak nemine +25% eklendi.");
                    soilSensor.applyActuatorEffect(25.0);
                    eventLogs.add("Adım 3 sulama müdahalesi uygulandı.");
                }
                readAllSensors();
                log("Simülasyon adım " + greenhouse.stepCount + " tamamlandı.");
            }

            @Override
            public List<String> getEventLogs() {
                return List.copyOf(eventLogs);
            }

            @Override
            public String buildReport() {
                return String.format(
                        "Rapor -> Adım: %d | Kayıt: %d | Olay: %d | Sıcaklık: %.2f°C | Nem: %.2f%% | Toprak Nemi: %.2f%% | Işık: %.2f | Hava: %.2f",
                        greenhouse.stepCount,
                        growthRecords.size(),
                        eventLogs.size(),
                        greenhouse.temperature,
                        greenhouse.humidity,
                        greenhouse.soilMoisture,
                        greenhouse.lightLevel,
                        greenhouse.ventilationLevel
                );
            }

            @Override
            public void printPlantControl() {
                Plant[] plants = { new Tomato(), new Cucumber(), new Lettuce(), new Pepper() };
                for (Plant plant : plants) {
                    System.out.printf("___%s___ (Sıcaklık: %.1f°C, Nem: %.1f%%, Toprak: %.1f%%, Işık: %.1f)%n",
                            plant.getName(),
                            greenhouse.temperature,
                            greenhouse.humidity,
                            greenhouse.soilMoisture,
                            greenhouse.lightLevel);
                }
            }

            private void log(String msg) {
                eventLogs.add(msg);
                System.out.println(msg);
            }
        };

        new ConsoleMenu(context, new Scanner(System.in)).start();
    }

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

    private void showStatus() {
        System.out.println("\n--- Sera Durumu ---");
        System.out.printf("Sıcaklık      : %.2f °C%n", greenhouse.getTemperature());
        System.out.printf("Hava Nemi     : %%%.2f%n", greenhouse.getHumidity());
        System.out.printf("Toprak Nemi   : %%%.2f%n", greenhouse.getSoilMoisture());
        System.out.printf("Işık          : %.2f%n", greenhouse.getLightLevel());
        System.out.printf("Havalandırma  : %.2f%n", greenhouse.getVentilationLevel());
    }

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

            int action = readInt("1 - Aç | 2 - Kapat: ");
            if (action != 1 && action != 2) {
                System.out.println("Geçersiz seçim! Sadece 1 (Aç) veya 2 (Kapat) girin.");
                continue;
            }

            greenhouse.setActuator(choice, action == 1);
        }
    }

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

    public interface GreenhouseContext {
        double getTemperature();
        default double getHumidity() {
            return 0.0;
        }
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