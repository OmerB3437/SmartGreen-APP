package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;

public class HeatingSystem extends Actuator {
    private double heatingRate;

    public HeatingSystem(String id, int powerLevel, boolean isOn, double heatingRate) {
        super(id, powerLevel, isOn);
        this.heatingRate = heatingRate;
    }

    @Override
    public void applyEffect(Greenhouse greenhouse) {
        if (greenhouse == null) {
            return;
        }

        if (greenhouse.temperature <= 15.0) {
            turnOn();
        } else if (greenhouse.temperature >= 30.0) {
            turnOff();
        }

        if (isOn()) {
            greenhouse.temperature += heatingRate;
        }
    }

    public double getHeatingRate() {
        return heatingRate;
    }

    public void setHeatingRate(double heatingRate) {
        this.heatingRate = heatingRate;
    }
}