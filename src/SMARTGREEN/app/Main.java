package SMARTGREEN.app;
import SMARTGREEN.model.actuator.*;
import SMARTGREEN.model.greenhouse.Greenhouse;
import SMARTGREEN.model.sensor.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import SMARTGREEN.model.plant.*;
import SMARTGREEN.automation.AutomationController;
import SMARTGREEN.model.monitoring.Alert;
import SMARTGREEN.model.monitoring.EventLog;
import SMARTGREEN.model.monitoring.Report;
import SMARTGREEN.repository.PlantRepository;
import SMARTGREEN.repository.SensorRepository;
import SMARTGREEN.service.ManualControlService;
import SMARTGREEN.service.MonitoringService;
import SMARTGREEN.service.PlantService;
import SMARTGREEN.service.SensorService;
import SMARTGREEN.simulation.SimulationEngine;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args){
// 1. Polymorphism: Referanslar üst sınıftan (Sensor), nesneler alt sınıflardan
        Sensor tempSensor = new TemperatureSensor("T-01", "Sera Sıcaklık", "Bölge A");
        Sensor humiditySensor = new HumiditySensor("H-01", "Sera Nem", "Bölge A");
        Sensor soilSensor = new SoilMoistureSensor("S-01", "Toprak Nem", "Bölge A");
        Sensor lightSensor = new LightSensor("L-01", "Sera Işık", "Bölge A");

        // 2. Tüm sensörleri tek bir listede toplama
        List<Sensor> sensors = new ArrayList<>();
        sensors.add(tempSensor);
        sensors.add(humiditySensor);
        sensors.add(soilSensor);
        sensors.add(lightSensor);

        // 3. 5 Adımlık Simülasyon Döngüsü
        for (int step = 1; step <= 5; step++) {
            System.out.println("=== ADIM " + step + " ===");

            // 3. adımda sulama sistemi devreye girmiş gibi müdahale simülasyonu
            if (step == 3) {
                System.out.println(">> [MÜDAHALE] Sulama sistemi çalıştı! Toprak nemine +25% eklendi.");
                soilSensor.applyActuatorEffect(25.0);
            }

            // Her sensör kendi fizik kuralına göre bir sonraki değeri hesaplar
            for (Sensor sensor : sensors) {
                sensor.readValue();
                System.out.printf("%-15s : %.2f %s%n",
                        sensor.getName(),
                        sensor.getCurrentValue(),
                        sensor.getUnit());
            }
            System.out.println();
      }
        plantControl(); 
        systemDemo();   
        SMARTGREEN.console.ConsoleMenu.main(args);
    }
    public static void read() {
        read(new Scanner(System.in));
    }

    public static void read(Scanner scanner) {
        Greenhouse greenhouse = new Greenhouse();

        // Sensör okumaları
        System.out.println("Güncel sıcaklık girin:");
        greenhouse.temperature = scanner.nextDouble();

        System.out.println("Güncel su oranı nedir:");
        greenhouse.soilMoisture = scanner.nextDouble();

        System.out.println("Işık miktarı nedir?");
        greenhouse.lightLevel = scanner.nextDouble();

        System.out.println("Hava miktarı nedir?");
        greenhouse.ventilationLevel = scanner.nextDouble();

        // Aktüatör kurulumu (çapraz kapatma referansı bağlanır)
        HeatingSystem heater = new HeatingSystem("HEAT-01", false, 1.5);
        CoolingSystem cooler = new CoolingSystem("COOL-01", false, 2.0, heater);
        IrrigationSystem watering = new IrrigationSystem("WATER-01", false, 3.0);
        LightingSystem lighting = new LightingSystem("LIGHT-01", false, 2.5);
        VentilationSystem ventilation = new VentilationSystem("VENTILATION-01", false, 4.0);

        List<Actuator> actuators = List.of(heater, cooler, watering, lighting, ventilation);

        // Sıcaklık, nem, ışık ve havalandırma kontrolü
        for (Actuator actuator : actuators) {
            if (actuator == heater && greenhouse.temperature >= 15.0) {
                heater.turnOff();
                continue;
            }
            if (actuator == cooler && greenhouse.temperature <= 30.0) {
                cooler.turnOff();
                continue;
            }
            actuator.control(greenhouse);
        }

        // Güncel sera değerleri
        System.out.printf("Güncel Durum -> Sıcaklık: %.2f | Nem: %.2f | Işık: %.2f | Hava: %.2f%n",
                greenhouse.temperature, greenhouse.soilMoisture,
                greenhouse.lightLevel, greenhouse.ventilationLevel);

        // Polimorfik aktüatör durum raporu
        for (Actuator actuator : actuators) {
            System.out.println("- " + actuator.getName() + " [" + actuator.getId() + "]: "
                    + (actuator.isOn() ? "AÇIK" : "KAPALI"));
        }
    }
}
    public static void plantControl() {

        Plant[] plants = { new Tomato(), new Cucumber(), new Lettuce(), new Pepper() };

     for(Plant plant : plants) {
         System.out.println("___"+  plant.getName() + "___");

             if(plant.isTemparatureOptimal(25)){
             System.out.println("sıcaklık uygun");

         }else {
             System.out.println("sıcaklık uygun degil");
         }
             if(plant.isHudimityOptimal(60.0)) {
            System.out.println("Hava nemi uygun");
        } else {
            System.out.println("Hava nemi uygun değil!");
        }

            if (plant.isSoilMoisture(50.0)) {
            System.out.println("Toprak nemi uygun");
        } else {
            System.out.println("Toprak nemi uygun değil!");
        }

        if (plant.isLightOptimal(20000)) {
            System.out.println("Işık uygun");
        } else {
            System.out.println("Işık uygun değil!");
        }
    }
}


    // ---------------------------------------------------------------
    // 3. Tüm sistem: repository -> service -> otomasyon -> simülasyon -> izleme -> rapor
    // ---------------------------------------------------------------
    public static void systemDemo() {
        System.out.println("\n========== 3. TÜM SİSTEM ==========");

        // Repository ve servisler
        SensorService sensorService = new SensorService(new SensorRepository());
        PlantService plantService = new PlantService(new PlantRepository());
        MonitoringService monitoring = new MonitoringService(sensorService);
        ManualControlService manualControl = new ManualControlService();

        // Sensörler: sıcak bir gün senaryosu (içeride 32°C, dışarıda 30°C)
        TemperatureSensor temp = new TemperatureSensor("T-01", "Sera Sıcaklık", "Bölge A", 32.0, 30.0);
        HumiditySensor humidity = new HumiditySensor("H-01", "Sera Nem", "Bölge A");
        SoilMoistureSensor soil = new SoilMoistureSensor("S-01", "Toprak Nem", "Bölge A", 45.0);
        LightSensor light = new LightSensor("L-01", "Sera Işık", "Bölge A");
        sensorService.addSensor(temp);
        sensorService.addSensor(humidity);
        sensorService.addSensor(soil);
        sensorService.addSensor(light);

        // Exception handling: aynı ID ile ikinci sensör eklenemez
        try {
            sensorService.addSensor(new TemperatureSensor("T-01", "Kopya", "Bölge B"));
        } catch (IllegalArgumentException e) {
            System.out.println("Beklenen hata: " + e.getMessage());
        }

        // Bitkiler ve hedef bitki profili
        plantService.addPlant(new Tomato(), new Lettuce(), new Pepper(), new Cucumber());
        Plant tomato = plantService.findPlant("Tomato");
        PlantProfile profile = new PlantProfile(1, "Domates Sırası", tomato, LocalDate.now(), "Bölge A");
        plantService.printSummary();

        // Aktüatörler (ısıtıcı ve soğutucu birbirine bağlı)
        HeatingSystem heater = new HeatingSystem("HEAT-01", false, 1.5);
        CoolingSystem cooler = new CoolingSystem("COOL-01", false, 2.0, heater);
        IrrigationSystem irrigation = new IrrigationSystem("WATER-01", false, 6.0);
        LightingSystem lighting = new LightingSystem("LIGHT-01", false, 3000.0);
        VentilationSystem ventilation = new VentilationSystem("FAN-01", false, 4.0);
        List<Actuator> actuators = List.of(heater, cooler, irrigation, lighting, ventilation);

        // Otomasyon kararları bitkinin ideal değerlerine göre verir
        AutomationController automation = new AutomationController(sensorService, tomato);
        for (Actuator actuator : actuators) {
            automation.addActuator(actuator);
            manualControl.addActuator(actuator);
        }

        Greenhouse greenhouse = new Greenhouse();
        SimulationEngine engine = new SimulationEngine(sensorService, greenhouse, actuators);
        EventLog eventLog = new EventLog();
        WaterTank tank = new WaterTank(100.0, 80.0);

        // Simülasyon: her adımda otomasyon karar verir, motor etkileri uygular
        engine.startSimulation();
        for (int step = 1; step <= 5; step++) {
            System.out.println("\n##### SERA ADIMI " + step + " #####");
            syncGreenhouse(greenhouse, temp, humidity, soil, light);
            double[] before = snapshot(greenhouse);

            automation.runCycle();           // hangi cihaz açılacak?
            engine.runSimulationStep();      // sensörleri oku + açık cihazların etkisini uygula
            pushEffectsToSensors(greenhouse, before, temp, humidity, soil, light);

            // Sulama açıksa depodan su harca
            if (irrigation.isOn()) {
                double used = tank.consumeWater(5.0);
                System.out.printf("Depodan %.1f L su kullanıldı (kalan: %.1f L)%n", used, tank.getCurrentLevel());
            }

            // İzleme: domatesin ideal aralığı dışındaki değerler için Alert oluştur
            checkAndLog(monitoring, eventLog, temp, tomato.getMinIdealTemperature(), tomato.getMaxIdealTemperature());
            checkAndLog(monitoring, eventLog, soil, tomato.getMinIdealSoilMoisture(), tomato.getMaxIdealSoilMoisture());

            // Büyüme kaydı (PlantProfile + GrowthRecord)
            profile.addRecord(new GrowthRecord(LocalDate.now().plusDays(step), 10.0 + step * 1.5,
                    temp.getCurrentValue(), humidity.getCurrentValue(),
                    soil.getCurrentValue(), light.getCurrentValue()));
        }
        engine.stopSimulation();

        // Manuel kontrol: ID veya isimle
        System.out.println("\n--- Manuel Kontrol ---");
       manualControl.turnOn(ventilation); // overloading: nesne ile
        manualControl.printStatus();
        manualControl.turnAllOff();

        // Exception handling: olmayan sensör
        try {
            sensorService.findSensor("YOK-01");
        } catch (IllegalArgumentException e) {
            System.out.println("Beklenen hata: " + e.getMessage());
        }

        // Özet ve rapor
        System.out.println("\n--- Özet ---");
        System.out.println("Son büyüme kaydı: " + profile.getLatestRecord());
        System.out.println("Toplam kayıt: " + profile.getRecordCount());
        sensorService.printSummary();
        monitoring.printSummary();
        automation.printSummary();
        System.out.println(new Report(eventLog));
    }

    // Sensör değerlerini Greenhouse'a kopyalar (tek doğru kaynak: sensörler)
    private static void syncGreenhouse(Greenhouse g, Sensor t, Sensor h, Sensor s, Sensor l) {
        g.temperature = t.getCurrentValue();
        g.humidity = h.getCurrentValue();
        g.soilMoisture = s.getCurrentValue();
        g.lightLevel = l.getCurrentValue();
        g.stepCount++;
    }

    private static double[] snapshot(Greenhouse g) {
        return new double[] { g.temperature, g.humidity, g.soilMoisture, g.lightLevel };
    }

    // Aktüatörlerin Greenhouse'ta yaptığı değişikliği sensörlere aktarır,
    // yoksa bir sonraki okumada bu etki kaybolur
    private static void pushEffectsToSensors(Greenhouse g, double[] before,
                                             Sensor t, Sensor h, Sensor s, Sensor l) {
        t.applyActuatorEffect(g.temperature - before[0]);
        h.applyActuatorEffect(g.humidity - before[1]);
        s.applyActuatorEffect(g.soilMoisture - before[2]);
        l.applyActuatorEffect(g.lightLevel - before[3]);
    }

    // Değer güvenli değilse MonitoringService uyarı yazar, EventLog'a Alert eklenir
    private static void checkAndLog(MonitoringService monitoring, EventLog log,
                                    Sensor sensor, double min, double max) {
   if (!monitoring.checkSensor(sensor.getId(), min, max)) { // ID ile kontrol
            log.addAlert(new Alert(sensor, min, max, Alert.Severity.WARNING));
        }
    }
}

