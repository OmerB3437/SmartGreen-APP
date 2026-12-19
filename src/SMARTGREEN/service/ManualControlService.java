package SMARTGREEN.service;

import SMARTGREEN.model.actuator.Actuator;

import java.util.ArrayList;
import java.util.List;

// Aktüatörleri (ısıtma, sulama, aydınlatma...) elle açıp kapatan servis
public class ManualControlService {

    private final List<Actuator> actuators = new ArrayList<>(); // kontrol edilen aktüatörler

    // Yeni aktüatör ekler, null ise hata verir
    public void addActuator(Actuator actuator) {
        if (actuator == null) {
            throw new IllegalArgumentException("Actuator cannot be null.");
        }
        actuators.add(actuator);
    }

    // Aktüatörü isme göre bulur, yoksa hata verir
    public Actuator findActuator(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Actuator name cannot be null or blank.");
        }
        for (Actuator actuator : actuators) {
            if (actuator.getName()!= null && actuator.getName().equalsIgnoreCase(name)) {
                return actuator;
            }
        }
        throw new IllegalArgumentException("Actuator not found: " + name);
    }

    // İsme göre aktüatörü açar
    public void turnOn(String name) {
        turnOn(findActuator(name));
    }

    // Overloading: aktüatör nesnesini açar
    public void turnOn(Actuator actuator) {
        actuator.turnOn();
        System.out.println(actuator.getName() + " is ON.");
    }

    // İsme göre aktüatörü kapatır
    public void turnOff(String name) {
        turnOff(findActuator(name));
    }

    // Overloading: aktüatör nesnesini kapatır
    public void turnOff(Actuator actuator) {
        actuator.turnOff();
        System.out.println(actuator.getName() + " is OFF.");
    }

    // Tüm aktüatörleri kapatır (acil durdurma)
    public void turnAllOff() {
        for (Actuator actuator : actuators) {
            actuator.turnOff();
        }
        System.out.println("All actuators are OFF.");
    }

    // Her aktüatörün açık/kapalı durumunu yazdırır
    public void printStatus() {
        if (actuators.isEmpty()) {
            System.out.println("No actuators found.");
            return;
        }
        for (Actuator actuator : actuators) {
            System.out.println(actuator.getName() + ": " + (actuator.isOn() ? "ON" : "OFF"));
        }
    }

    // Toplam aktüatör sayısını yazdırır
    public void printSummary() {
        System.out.println("[Manual Control Service] Total actuators: " + actuators.size());
    }

    // Overriding: servis adını döndürür
    @Override
    public String toString() {
        return "Manual Control Service";
    }
}
