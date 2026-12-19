package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;

public abstract class Actuator {
    protected final String id;
    protected boolean isOn;

    public Actuator(String id, boolean isOn) {
        this.id = id;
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

    public String getId() {
        return id;
    }

    public String getName() {
        return id;
    }

    public abstract void applyEffect(Greenhouse greenhouse);
}