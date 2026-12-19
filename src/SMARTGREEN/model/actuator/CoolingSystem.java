package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;

public class CoolingSystem extends Actuator {
    private double coolingRate;

    public CoolingSystem(String id, boolean isOn, double coolingRate) {
        super(id, isOn);
        this.coolingRate = coolingRate;
    }
public void turnOn(){
        super.turnOn();;
        System.out.println("["+id+"]Soğutucu açıldı");
}
    @Override
    public void applyEffect(Greenhouse greenhouse) {
        if (greenhouse == null) {
            return;
        }
        if (greenhouse.temperature > 25.0) {
            turnOn();
        } else if (greenhouse.temperature < 22.0) {
            turnOff();
        }

        if (isOn()) {
            greenhouse.temperature -= coolingRate;
        }
    }

    public double getCoolingRate() {
        return coolingRate;
    }

    public void setCoolingRate(double coolingRate) {
        this.coolingRate = coolingRate;
    }
}