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


