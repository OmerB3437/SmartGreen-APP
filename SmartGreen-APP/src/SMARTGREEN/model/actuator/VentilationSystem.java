package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;

public class VentilationSystem extends Actuator {
    private double ventilationRate;

    public VentilationSystem(String id, int powerLevel, boolean isOn, double ventilationRate) {
        super(id, powerLevel, isOn);
        this.ventilationRate = ventilationRate;
    }

    @Override
    public void applyEffect(Greenhouse greenhouse) {
        if (greenhouse == null) {
            return;
        }

        if (greenhouse.ventilationLevel <= 10.0) {
            turnOn();
        } else if (greenhouse.ventilationLevel >= 50.0) {
            turnOff();
        }

        if (isOn()) {
            greenhouse.ventilationLevel += ventilationRate;
        }
    }

    public double getVentilationRate() {
        return ventilationRate;
    }

    public void setVentilationRate(double ventilationRate) {
        this.ventilationRate = ventilationRate;
    }
}