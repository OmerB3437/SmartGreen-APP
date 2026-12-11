package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;

public class LightingSystem extends Actuator {
    private double lightRate;

    public LightingSystem(String id, int powerLevel, boolean isOn, double lightRate) {
        super(id, powerLevel, isOn);
        this.lightRate = lightRate;
    }

    @Override
    public void applyEffect(Greenhouse greenhouse) {
        if (greenhouse == null) {
            return;
        }

        if (greenhouse.lightLevel <= 300) {
            turnOn();
        } else if (greenhouse.lightLevel >= 500) {
            turnOff();
        }

        if (isOn()) {
            greenhouse.lightLevel += lightRate;
        }
    }

    public double getLightRate() {
        return lightRate;
    }

    public void setLightRate(double lightRate) {
        this.lightRate = lightRate;
    }
}