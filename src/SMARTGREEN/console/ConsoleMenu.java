package SMARTGREEN.console;

import SMARTGREEN.model.actuator.Actuator;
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
import java.util.Map;
import java.util.Objects;
import java.util.Scanner;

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
        // 4 bağımsız sera bölgesi (her birinin kendi bitkisi, sensörleri ve aktüatörleri var)
        List<ZoneData> zones = List.of(
                new ZoneData("Bölge A", new Tomato(),   22.0, 16.0, 65.0, 45.0, 60.0, 22000.0, 28000.0),
                new ZoneData("Bölge B", new Cucumber(), 25.0, 19.0, 72.0, 50.0, 68.0, 18000.0, 24000.0),
                new ZoneData("Bölge C", new Lettuce(),  18.0, 12.0, 68.0, 62.0, 72.0, 12000.0, 16000.0),
                new ZoneData("Bölge D", new Pepper(),   26.0, 20.0, 62.0, 40.0, 58.0, 26000.0, 35000.0)
        );

        final ZoneData[] activeZone = { zones.get(0) };
        List<String> eventLogs = new ArrayList<>();
        List<Double> growthRecords = new ArrayList<>();

        GreenhouseContext context = new GreenhouseContext() {
            private ZoneData z() {
                return activeZone[0];
            }

            @Override
            public String getActiveZoneLabel() {
                return z().zoneName + " (" + z().plant.getName() + ")";
            }

            @Override
            public List<String> getZoneLabels() {
                List<String> labels = new ArrayList<>();
                for (ZoneData zone : zones) {
                    labels.add(zone.zoneName + " (" + zone.plant.getName() + ")");
                }
                return labels;
            }

            @Override
            public void switchZone(int index) {
                if (index < 0 || index >= zones.size()) {
                    System.out.println("Geçersiz bölge seçimi.");
                    return;
                }
                activeZone[0] = zones.get(index);
                log("Aktif bölge değiştirildi -> " + getActiveZoneLabel());
            }

            @Override
            public double getTemperature() {
                return z().state.temperature;
            }

            @Override
            public double getHumidity() {
                return z().state.humidity;
            }

            @Override
            public double getSoilMoisture() {
                return z().state.soilMoisture;
            }

            @Override
            public double getLightLevel() {
                return z().state.lightLevel;
            }

            @Override
            public double getVentilationLevel() {
                return z().state.ventilationLevel;
            }

            @Override
            public void setActuator(int actuatorId, boolean turnOn) {
                ZoneData zone = z();
                Actuator actuator = zone.actuators.get(actuatorId);
                if (actuator == null) {
                    System.out.println("Bilinmeyen aktüatör ID: " + actuatorId);
                    return;
                }

                if (turnOn) {
                    // Isıtıcı ve soğutucunun aynı anda çalışmasını engelle
                    if (actuatorId == 1) {
                        zone.actuators.get(2).turnOff();
                    } else if (actuatorId == 2) {
                        zone.actuators.get(1).turnOff();
                    }
                    actuator.turnOn();
                    actuator.applyEffect(zone.state);
                } else {
                    actuator.turnOff();
                }

                log("[" + zone.zoneName + "] " + actuator.getName() + " (#" + actuatorId + ") -> " + (turnOn ? "AÇIK" : "KAPALI"));
            }

            @Override
            public void setEnvironmentValues(double temp, double humidity, double soil, double light, double vent) {
                ZoneData zone = z();
                zone.state.temperature = temp;
                zone.state.humidity = humidity;
                zone.state.soilMoisture = soil;
                zone.state.lightLevel = light;
                zone.state.ventilationLevel = vent;
                log(String.format("[%s] Manuel değerler girildi -> T: %.2f°C, H: %.2f%%, S: %.2f%%, L: %.2f, V: %.2f",
                        zone.zoneName, temp, humidity, soil, light, vent));
            }

            @Override
            public void evaluateThresholds() {
                for (ZoneData zone : zones) {
                    Greenhouse g = zone.state;
                    Plant p = zone.plant;

                    Actuator heater = zone.actuators.get(1);
                    Actuator cooler = zone.actuators.get(2);
                    Actuator watering = zone.actuators.get(3);
                    Actuator lighting = zone.actuators.get(4);
                    Actuator ventilation = zone.actuators.get(5);

                    System.out.println("\n--- [" + zone.zoneName + " - " + p.getName() + "] ---");

                    // Bitkiye özel sıcaklık aralığı kontrolü
                    if (g.temperature < p.getMinIdealTemperature()) {
                        cooler.turnOff();
                        heater.turnOn();
                        heater.applyEffect(g);
                        log("[" + zone.zoneName + "] Sıcaklık DÜŞÜK (< " + p.getMinIdealTemperature() + "°C) -> Isıtma açıldı.");
                    } else if (g.temperature > p.getMaxIdealTemperature()) {
                        heater.turnOff();
                        cooler.turnOn();
                        cooler.applyEffect(g);
                        log("[" + zone.zoneName + "] Sıcaklık YÜKSEK (> " + p.getMaxIdealTemperature() + "°C) -> Soğutma açıldı.");
                    } else {
                        heater.turnOff();
                        cooler.turnOff();
                        log("[" + zone.zoneName + "] Sıcaklık İDEAL aralıkta.");
                    }

                    // Diğer aktüatörler için polimorfik kontrol
                    for (Actuator actuator : List.of(watering, lighting, ventilation)) {
                        actuator.control(g);
                        log("[" + zone.zoneName + "] " + actuator.getName() + " kontrol edildi -> " + (actuator.isOn() ? "AÇIK" : "KAPALI"));
                    }
                }
            }

            @Override
            public void addGrowthRecord(double heightCm) {
                if (heightCm < 0) {
                    System.out.println("Bitki boyu negatif olamaz.");
                    return;
                }
                growthRecords.add(heightCm);
                log("[" + z().zoneName + "] Kayıt eklendi: " + heightCm + " cm");
            }

            @Override
            public List<String> listSensors() {
                List<String> out = new ArrayList<>();
                for (ZoneData zone : zones) {
                    out.add("\n--- [" + zone.zoneName + " - " + zone.plant.getName() + "] ---");
                    for (Sensor s : zone.sensors) {
                        out.add(String.format("  %s (%s): %.2f %s",
                                s.getName(), s.getLocation(), s.getCurrentValue(), s.getUnit()));
                    }
                }
                return out;
            }

            @Override
            public void readAllSensors() {
                for (ZoneData zone : zones) {
                    System.out.println("\n--- [" + zone.zoneName + " - " + zone.plant.getName() + "] ---");
                    for (Sensor sensor : zone.sensors) {
                        sensor.readValue();
                        System.out.printf("  %-24s : %.2f %s%n",
                                sensor.getName(), sensor.getCurrentValue(), sensor.getUnit());
                    }
                    zone.state.temperature = zone.sensors.get(0).getCurrentValue();
                    zone.state.humidity = zone.sensors.get(1).getCurrentValue();
                    zone.state.soilMoisture = zone.sensors.get(2).getCurrentValue();
                    zone.state.lightLevel = zone.sensors.get(3).getCurrentValue();
                    log("[" + zone.zoneName + "] Sensörler okundu ve bölge durumu güncellendi.");
                }
            }

            @Override
            public void startSimulation(int steps) {
                for (int i = 0; i < steps; i++) {
                    stepSimulation();
                }
            }

            @Override
            public void stepSimulation() {
                for (ZoneData zone : zones) {
                    zone.state.stepCount++;
                    System.out.println("=== [" + zone.zoneName + " - " + zone.plant.getName() + "] ADIM " + zone.state.stepCount + " ===");
                    if (zone.state.stepCount == 3 && zone.sensors.get(2).getCurrentValue() < zone.plant.getMinIdealSoilMoisture()) {
                        System.out.println(">> [MÜDAHALE] Toprak nemi düşük, sulama sistemi çalıştı! (+25%)");
                        zone.sensors.get(2).applyActuatorEffect(25.0);
                        eventLogs.add("[" + zone.zoneName + "] Adım 3 sulama müdahalesi uygulandı.");
                    }
                    for (Sensor sensor : zone.sensors) {
                        sensor.readValue();
                    }
                    zone.state.temperature = zone.sensors.get(0).getCurrentValue();
                    zone.state.humidity = zone.sensors.get(1).getCurrentValue();
                    zone.state.soilMoisture = zone.sensors.get(2).getCurrentValue();
                    zone.state.lightLevel = zone.sensors.get(3).getCurrentValue();
                    log("[" + zone.zoneName + "] Simülasyon adım " + zone.state.stepCount + " tamamlandı.");
                }
            }

            @Override
            public List<String> getEventLogs() {
                return List.copyOf(eventLogs);
            }

            @Override
            public String buildReport() {
                StringBuilder report = new StringBuilder();
                report.append(String.format(
                        "\n=== GENEL SERA RAPORU (Toplam Kayıt: %d | Toplam Olay: %d) ===\n",
                        growthRecords.size(), eventLogs.size()
                ));

                for (ZoneData zone : zones) {
                    Greenhouse g = zone.state;
                    StringBuilder states = new StringBuilder();
                    for (int i = 1; i <= 5; i++) {
                        Actuator actuator = zone.actuators.get(i);
                        if (states.length() > 0) {
                            states.append(", ");
                        }
                        states.append(actuator.getId()).append("=").append(actuator.isOn() ? "AÇIK" : "KAPALI");
                    }
                    report.append(String.format(
                            "Rapor [%s - %s] -> Adım: %d | T: %.2f°C | Nem: %.2f%% | Toprak: %.2f%% | Işık: %.2f | Hava: %.2f | Aktüatörler: [%s]\n",
                            zone.zoneName, zone.plant.getName(), g.stepCount,
                            g.temperature, g.humidity, g.soilMoisture, g.lightLevel, g.ventilationLevel, states
                    ));
                }
                return report.toString();
            }

            @Override
            public void printPlantControl() {
                for (ZoneData zone : zones) {
                    Plant p = zone.plant;
                    Greenhouse g = zone.state;
                    System.out.printf("%n[%s] %s%n", zone.zoneName, p.getName());
                    System.out.printf("  Sıcaklık    : %.1f°C  (İdeal: %.1f-%.1f°C -> %s)%n",
                            g.temperature, p.getMinIdealTemperature(), p.getMaxIdealTemperature(),
                            status(g.temperature, p.getMinIdealTemperature(), p.getMaxIdealTemperature()));
                    System.out.printf("  Hava Nemi   : %.1f%%   (İdeal: %.1f-%.1f%%  -> %s)%n",
                            g.humidity, p.getMinIdealHumidity(), p.getMaxIdealHumidity(),
                            status(g.humidity, p.getMinIdealHumidity(), p.getMaxIdealHumidity()));
                    System.out.printf("  Toprak Nemi : %.1f%%   (İdeal: %.1f-%.1f%%  -> %s)%n",
                            g.soilMoisture, p.getMinIdealSoilMoisture(), p.getMaxIdealSoilMoisture(),
                            status(g.soilMoisture, p.getMinIdealSoilMoisture(), p.getMaxIdealSoilMoisture()));
                    System.out.printf("  Işık        : %.1f    (İdeal: %.1f-%.1f   -> %s)%n",
                            g.lightLevel, p.getMinIdealLight(), p.getMaxIdealLight(),
                            status(g.lightLevel, p.getMinIdealLight(), p.getMaxIdealLight()));
                }
            }

            private String status(double value, double min, double max) {
                if (value < min) return "DÜŞÜK";
                if (value > max) return "YÜKSEK";
                return "İDEAL";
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
                case 10 -> zoneSelectionMenu();
                case 0 -> {
                    System.out.println("Konsol menüden çıkılıyor.");
                    running = false;
                }
                default -> System.out.println("Geçersiz seçim! 0-10 arası girin.");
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
        System.out.println("8. Tüm Bölgeler ve Bitki Değerleri");
        System.out.println("9. Manuel Sera Değerleri Gir");
        System.out.println("10. Aktif Bölgeyi Değiştir");
        System.out.println("0. Çıkış");
        System.out.println("===============================");
    }

    private void zoneSelectionMenu() {
        System.out.println("\n--- Bölge Seçimi ---");
        List<String> labels = greenhouse.getZoneLabels();
        for (int i = 0; i < labels.size(); i++) {
            System.out.println((i + 1) + ". " + labels.get(i));
        }
        int pick = readInt("Bölge no: ");
        if (pick >= 1 && pick <= labels.size()) {
            greenhouse.switchZone(pick - 1);
        } else {
            System.out.println("Geçersiz seçim!");
        }
    }

    private void showStatus() {
        System.out.println("\n--- Tüm Bölgelerin Güncel Sera Durumu ---");
        greenhouse.printPlantControl();
    }

    private void manualActuatorMenu() {
        System.out.println("\n--- Aktüatör Kontrolü ---");
        zoneSelectionMenu();

        while (true) {
            System.out.println("\n--- Aktüatör Kontrolü [" + greenhouse.getActiveZoneLabel() + "] ---");
            System.out.println("1. Isıtma (HeatingSystem)");
            System.out.println("2. Soğutma (CoolingSystem)");
            System.out.println("3. Sulama (IrrigationSystem)");
            System.out.println("4. Aydınlatma (LightingSystem)");
            System.out.println("5. Havalandırma (VentilationSystem)");
            System.out.println("0. Geri");

            int choice = readInt("Seçiminiz: ");
            if (choice == 0) return;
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
        zoneSelectionMenu();

        System.out.println("\nSeçilen bölge için yeni değerleri girin [" + greenhouse.getActiveZoneLabel() + "]:");
        double temp = readDouble("Sıcaklık (°C): ");
        double humidity = readDouble("Hava nemi (%): ");
        double soil = readDouble("Toprak nemi (%): ");
        double light = readDouble("Işık seviyesi: ");
        double vent = readDouble("Havalandırma: ");
        greenhouse.setEnvironmentValues(temp, humidity, soil, light, vent);
        showStatus();
    }

    private void checkThresholds() {
        System.out.println("\nTüm bölgeler için eşik değerleri kontrol ediliyor...");
        greenhouse.evaluateThresholds();
    }

    private void addGrowthRecordMenu() {
        double heightCm = readDouble("Bitki boyu (cm): ");
        greenhouse.addGrowthRecord(heightCm);
    }

    private void sensorMenu() {
        System.out.println("\n--- Sensör İşlemleri (Tüm Bölgeler) ---");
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
            if (!scanner.hasNextLine()) return 0;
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
            if (!scanner.hasNextLine()) return 0.0;
            String line = scanner.nextLine().trim().replace(',', '.');
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("Geçerli sayı girin.");
            }
        }
    }

        static class ZoneData {
            final String zoneName;
            final Plant plant;
            final Greenhouse state;
            final List<Sensor> sensors;
            final Map<Integer, Actuator> actuators;

            ZoneData(String zoneName, Plant plant,
                     double startTemp, double ambientTemp,
                     double startHumidity, double ambientHumidity,
                     double startSoil,
                     double startLight, double ambientLight) {
                this.zoneName = zoneName;
                this.plant = plant;
                this.state = new Greenhouse();

                Sensor t = new TemperatureSensor("T-" + zoneName, plant.getName() + " Sıcaklık", zoneName, startTemp, ambientTemp);
                Sensor h = new HumiditySensor("H-" + zoneName, plant.getName() + " Hava Nem", zoneName, startHumidity, ambientHumidity);
                Sensor s = new SoilMoistureSensor("S-" + zoneName, plant.getName() + " Toprak Nem", zoneName, startSoil);
                Sensor l = new LightSensor("L-" + zoneName, plant.getName() + " Işık", zoneName, startLight, ambientLight);
                this.sensors = List.of(t, h, s, l);

                HeatingSystem heater = new HeatingSystem("HEAT-" + zoneName, false, 1.5);
                CoolingSystem cooler = new CoolingSystem("COOL-" + zoneName, false, 2.0, heater);
                IrrigationSystem watering = new IrrigationSystem("WATER-" + zoneName, false, 3.0);
                LightingSystem lighting = new LightingSystem("LIGHT-" + zoneName, false, 2.5);
                VentilationSystem ventilation = new VentilationSystem("VENT-" + zoneName, false, 4.0);
                this.actuators = Map.of(
                        1, heater,
                        2, cooler,
                        3, watering,
                        4, lighting,
                        5, ventilation
                );
            }
        }


    public interface GreenhouseContext {
        default String getActiveZoneLabel() { return "Varsayılan Bölge"; }
        default List<String> getZoneLabels() { return List.of(); }
        default void switchZone(int index) {}

        double getTemperature();
        default double getHumidity() { return 0.0; }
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