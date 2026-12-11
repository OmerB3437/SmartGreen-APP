package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;

public abstract class Actuator {
    protected String id;
    protected boolean isOn;
    protected int powerLevel;

    public Actuator(String id, int powerLevel, boolean isOn) {
        this.id = id;
        this.powerLevel = powerLevel;
        this.isOn = isOn;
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

    public abstract void applyEffect(Greenhouse greenhouse);
    // Her cihaz çalıştığında farklı etki eder.
}