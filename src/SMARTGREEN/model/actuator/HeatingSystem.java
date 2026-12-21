package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;

public class HeatingSystem extends Actuator {
    private double heatingRate;

    public HeatingSystem(String id, boolean isOn, double heatingRate) {
        super(id,isOn);
        this.heatingRate = Math.max(0.0, heatingRate);
    }

    @Override
    public void applyEffect(Greenhouse greenhouse) {
        if (greenhouse == null) {
            return;}
            if (isOn() && heatingRate > 0) {
                greenhouse.temperature += heatingRate;
            }
        }


    public double getHeatingRate() {
        return heatingRate;
    }

    public void setHeatingRate(double heatingRate) {
        this.heatingRate = Math.max(0.0, heatingRate);
    }

        }