package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;

public class VentilationSystem extends Actuator {
    private double ventilationRate;

    public VentilationSystem(String id, boolean isOn, double ventilationRate) {
        super(id, isOn);
        this.ventilationRate = Math.max(0.0, ventilationRate);
    }

    @Override
    public void applyEffect(Greenhouse greenhouse) {
        if (greenhouse == null) {
            return;
        }

        if (isOn()) {
            greenhouse.ventilationLevel += ventilationRate;
        }
    }

    public double getVentilationRate() {
        return ventilationRate;
    }

    public void setVentilationRate(double ventilationRate) {
        this.ventilationRate = Math.max(0.0, ventilationRate);
    }
}