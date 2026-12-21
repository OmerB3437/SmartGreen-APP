package SMARTGREEN.app;

import SMARTGREEN.model.greenhouse.Greenhouse;
import SMARTGREEN.model.sensor.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import SMARTGREEN.model.plant.*;

public class sMain {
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
    public void read() {
        Scanner scanner = new Scanner(System.in);
        Greenhouse greenhouse = new Greenhouse();

        System.out.println("Güncel sıcaklık girin:");
        greenhouse.temperature = scanner.nextDouble();
        if (greenhouse.temperature >= 15.0 && greenhouse.temperature <= 30.0) {
            System.out.println("Sıcaklık güvenli aralıkta");
        } else {
            System.out.println("Sıcaklık güvenli aralıkta değil uyarı çalışsın");
        }

        System.out.println("Güncel su oranı nedir:");
        greenhouse.soilMoisture = scanner.nextDouble();
        if (greenhouse.soilMoisture >= 30.0 && greenhouse.soilMoisture <= 70.0) {
            System.out.println("Su yeterli");
        } else if (greenhouse.soilMoisture > 70.0) {
            System.out.println("Su fazla uyarı çalışsın");
        } else {
            System.out.println("Su az sulama sistemi açılsın");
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









