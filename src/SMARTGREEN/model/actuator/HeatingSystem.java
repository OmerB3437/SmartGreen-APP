package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;

public class HeatingSystem extends Actuator {
    private double heatingRate;

    public HeatingSystem(String id, boolean isOn, double heatingRate) {
        super(id,isOn);
        this.heatingRate = heatingRate;
    }

    @Override
    public void applyEffect(Greenhouse greenhouse) {
        if (heatingRate<=0) {
            return;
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