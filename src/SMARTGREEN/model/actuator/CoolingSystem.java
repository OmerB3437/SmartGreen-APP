package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;

public class CoolingSystem extends Actuator {
    private double coolingRate;

    public CoolingSystem(String id, int powerLevel, boolean isOn, double coolingRate) {
        super(id, powerLevel, isOn);
        this.coolingRate = coolingRate;
    }

    @Override
    public void applyEffect(Greenhouse greenhouse) {
        if (greenhouse == null) {
            return;
        }

        // Sensör verisi bağlanana kadar geçici test sıcaklığı
        greenhouse.temperature = 32.0;

        if (greenhouse.temperature > 25.0) {
            turnOn();
        } else if (greenhouse.temperature < 22.0) {
            turnOff();
        }

        if (isOn()) {
            greenhouse.temperature = greenhouse.temperature - coolingRate;
        }
    }

    public double getCoolingRate() {
        return coolingRate;
    }

    public void setCoolingRate(double coolingRate) {
        this.coolingRate = coolingRate;
    }
}