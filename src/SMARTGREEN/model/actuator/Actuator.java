package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;

public abstract class Actuator {
    protected final String id;
    public boolean isOn;
    private final double minSafe;
    private final double maxSafe;
    private final String name;

    public Actuator(String id, boolean isOn, double minSafe, double maxSafe, String name) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Actuator id cannot be null or blank.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Actuator name cannot be null or blank.");
        }
        if (!Double.isFinite(minSafe) || !Double.isFinite(maxSafe) || minSafe > maxSafe) {
            throw new IllegalArgumentException("Invalid safe range: minSafe=" + minSafe + ", maxSafe=" + maxSafe);
            //Double.isNaN sadece NaN yakalar; !Double.isFinite ise hem NaN hem de Infinity / -Infinity (sonsuz) değerlerini yakalar.
        }
        this.id = id;
        this.isOn = isOn;
        this.minSafe = minSafe;
        this.maxSafe = maxSafe;
        this.name = name;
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
        return name;
    }

    // Her aktüatör kendi sensör değerini Greenhouse'tan okur
    public abstract double readValue(Greenhouse greenhouse);

    // Ortak aralık kontrolü: tek yerde yazılır, tüm aktüatörler kullanır
    public void control(Greenhouse greenhouse) {
        if (greenhouse == null) {
            return;
        }
        double value = readValue(greenhouse);
        if (!Double.isFinite(value)) {
            System.out.println(name + " geçersiz sensör değeri");
            turnOff();
            return;
        }

        if (value >= minSafe && value <= maxSafe) {
            System.out.println(name + " güvenli aralıkta");
            turnOff();
        } else if (value <= minSafe) {
            onLowValue(greenhouse);
        } else {
            onHighValue(greenhouse);
        }
    }

    public void onLowValue(Greenhouse greenhouse) {
        System.out.println(name + " düşük, açılıyor");
        turnOn();
        applyEffect(greenhouse);
    }

    public void onHighValue(Greenhouse greenhouse) {
        System.out.println(name + " yüksek uyarı");
        turnOff();
    }

    public abstract void applyEffect(Greenhouse greenhouse);
}
