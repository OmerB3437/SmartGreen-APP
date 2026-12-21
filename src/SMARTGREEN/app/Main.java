package SMARTGREEN.app;

import SMARTGREEN.model.actuator.*;
import SMARTGREEN.model.greenhouse.Greenhouse;
import SMARTGREEN.model.sensor.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import SMARTGREEN.model.plant.*;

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
        read();
    }
    public static void read() {
        Scanner scanner = new Scanner(System.in);
        Greenhouse greenhouse = new Greenhouse();
        HeatingSystem heater = new HeatingSystem("HEAT-01", false, 1.5);
        CoolingSystem cooler = new CoolingSystem("COOL-01", false, 2.0);
        IrrigationSystem watering = new IrrigationSystem("WATER-01",false,3.0);
        VentilationSystem ventilation =new VentilationSystem("VENTILATION-01",false,4.0);
        LightingSystem lighting =new LightingSystem("LIGHT-01",false,2.5);
        //sıcaklık
        System.out.println("Güncel sıcaklık girin:");
        greenhouse.temperature = scanner.nextDouble();
        if (greenhouse.temperature >= 15.0 && greenhouse.temperature <= 30.0) {
            System.out.println("Sıcaklık güvenli aralıkta");
            if(heater.isOn()){
                heater.turnOff();
            }if(cooler.isOn()){
                cooler.turnOff();
            }
        } else if(greenhouse.temperature>30) {
            System.out.println("Sıcaklık güvenli aralıkta değil uyarı çalışsın");
            cooler.turnOn();
            cooler.applyEffect(greenhouse);
        }else{
            System.out.println("sıcaklık güvenli aralıkta değil");
            heater.turnOn();
            heater.applyEffect(greenhouse);
        }
        //sulama
        System.out.println("Güncel su oranı nedir:");
        greenhouse.soilMoisture = scanner.nextDouble();
        if (greenhouse.soilMoisture >= 30.0 && greenhouse.soilMoisture <= 70.0) {
            System.out.println("Su yeterli");
            if(watering.isOn()){
               watering.turnOff();
            }
        } else if (greenhouse.soilMoisture > 70.0) {
            System.out.println("Su fazla uyarı");
        } else {
            System.out.println("Su az sulama sistemi açılsın");
            watering.turnOn();
            watering.applyEffect(greenhouse);
        }
        //ışıklandıma
        System.out.println("Işık miktarı nedir?");
        greenhouse.lightLevel=scanner.nextDouble();
        if(greenhouse.lightLevel>=300&& greenhouse.lightLevel<=500){
            System.out.println("Işık yeterli");
            lighting.turnOff();
    }else if(greenhouse.lightLevel<300){
            System.out.println("Işık az ışıklandırma açılsın");
            lighting.turnOn();
            lighting.applyEffect(greenhouse);
        }else{
            System.out.println("Işık fazla uyarı verilsin");
            lighting.turnOff();
        }
        //havalandırma
        System.out.println("Hava miktarı nedir?");
        greenhouse.ventilationLevel=scanner.nextDouble();
        if(greenhouse.ventilationLevel>=10&& greenhouse.ventilationLevel<=50){
            System.out.println("Hava yeterli");
            ventilation.turnOff();
        }else if(greenhouse.ventilationLevel<100){
            System.out.println("Hava az havalandırma açılsın");
            ventilation.turnOn();
            ventilation.applyEffect(greenhouse);
        }else{
            System.out.println("Hava fazla uyarı verilsin");
            ventilation.turnOff();
        }
        System.out.printf("Güncel Durum -> Sıcaklık: %.2f | Nem: %.2f | Işık: %.2f | Hava: %.2f%n",
                greenhouse.temperature, greenhouse.soilMoisture,
                greenhouse.lightLevel, greenhouse.ventilationLevel);

        scanner.close();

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
         if(plant.isHumidityOptimal(60)) {
            System.out.println("Hava nemi uygun");
        } else {
            System.out.println("Hava nemi uygun değil!");
        }

        if (plant.isSoilMoistureOptimal(50)) {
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
}}

 // Servis katmanı, otomasyon, simülasyon ve izlemenin birlikte çalışmasını gösterir
 public static void serviceDemo() {
        System.out.println("\n=== SERVİS VE OTOMASYON ===");

        // 1. Sensörleri ekle
        SensorService sensorService = new SensorService(new SensorRepository());
        sensorService.addSensor(new TemperatureSensor("T-01", "Sera Sıcaklık", "Bölge A"));
        sensorService.addSensor(new HumiditySensor("H-01", "Sera Nem", "Bölge A"));
        sensorService.addSensor(new SoilMoistureSensor("S-01", "Toprak Nem", "Bölge A"));
        sensorService.addSensor(new LightSensor("L-01", "Sera Işık", "Bölge A"));

        // 2. Bitkileri ekle (overloading: tek seferde birden fazla bitki)
        PlantService plantService = new PlantService(new PlantRepository());
        plantService.addPlant(new Tomato(), new Lettuce(), new Pepper(), new Cucumber());
        Plant plant = plantService.getAllPlants().get(0);

        // 3. Cihazları oluştur
        HeatingSystem heater = new HeatingSystem("HEAT-01", false, 1.5);
        CoolingSystem cooler = new CoolingSystem("COOL-01", false, 2.0);
        IrrigationSystem watering = new IrrigationSystem("WATER-01", false, 3.0);

        List<Actuator> actuators = new ArrayList<>();
        actuators.add(heater);
        actuators.add(cooler);
        actuators.add(watering);

        // 4. Otomasyon ve manuel kontrol için cihazları ekle
        AutomationController automation = new AutomationController(sensorService, plant);
        ManualControlService manual = new ManualControlService();
        for (Actuator actuator : actuators) {
            automation.addActuator(actuator);
            manual.addActuator(actuator);
        }

        // 5. Simülasyon ölçüm alır, otomasyon cihazları açar/kapatır
        SimulationEngine simulation = new SimulationEngine(sensorService, new Greenhouse(), actuators);
        simulation.runSimulation(1);
        automation.runCycle();
        manual.printStatus();

        // 6. Sıcaklık bitki için uygun mu kontrol et
        MonitoringService monitoring = new MonitoringService(sensorService);
        monitoring.checkSensor("T-01", plant.getMinIdealTemperature(), plant.getMaxIdealTemperature());

        // 7. Cihazı elle aç
        manual.turnOn("HEAT-01");

        // 8. Hata yönetimi: olmayan sensör aranırsa
        try {
            sensorService.findSensor("YOK-01");
        } catch (IllegalArgumentException e) {
            System.out.println("Hata: " + e.getMessage());
        }

        // 9. Özet
        sensorService.printSummary();
        plantService.printSummary();
        monitoring.printSummary();
        manual.printSummary();
    }
