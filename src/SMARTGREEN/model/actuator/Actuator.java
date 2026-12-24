package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;

public abstract class Actuator {
    public final String id;
    public boolean isOn;
    private final double minSafe;
    private final double maxSafe;
    private final String label;

    public Actuator(String id, boolean isOn, double minSafe, double maxSafe, String label) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Actuator id cannot be null or blank.");
        }
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("Actuator label cannot be null or blank.");
        }
        if (Double.isNaN(minSafe) || Double.isNaN(maxSafe) || minSafe > maxSafe) {
            throw new IllegalArgumentException("Invalid safe range: minSafe=" + minSafe + ", maxSafe=" + maxSafe);
        }
        this.id = id;
        this.isOn = isOn;
        this.minSafe = minSafe;
        this.maxSafe = maxSafe;
        this.label = label;
    }

    public void turnOn() {
        this.isOn = true;
    }

    public void turnOff() {
        this.isOn = false;
    }

    public boolean isOn() {
        return isOn;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return label;
    }

    // Her aktüatör kendi sensör değerini Greenhouse'tan okur
    public abstract double readValue(Greenhouse greenhouse);

    // Ortak aralık kontrolü: tek yerde yazılır, tüm aktüatörler kullanır
    public void control(Greenhouse greenhouse) {
        if (greenhouse == null) {
            return;
        }
        double value = readValue(greenhouse);
        if (Double.isNaN(value)) {
            System.out.println(label + " geçersiz sensör değeri");
            turnOff();
            return;
        }

        if (value >= minSafe && value <= maxSafe) {
            System.out.println(label + " güvenli aralıkta");
            turnOff();
        } else if (value < minSafe) {
            onLowValue(greenhouse);
        } else {
            onHighValue(greenhouse);
        }
    }

    public void onLowValue(Greenhouse greenhouse) {
        System.out.println(label + " düşük, açılıyor");
        turnOn();
        applyEffect(greenhouse);
    }

    public void onHighValue(Greenhouse greenhouse) {
        System.out.println(label + " yüksek uyarı");
        turnOff();
    }

    public abstract void applyEffect(Greenhouse greenhouse);
}