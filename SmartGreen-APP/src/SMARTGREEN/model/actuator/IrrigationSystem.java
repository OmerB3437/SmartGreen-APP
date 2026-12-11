package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;

public class IrrigationSystem extends Actuator {
    private double irrigationAmount;
    private double minMoisture = 30.0;
    private double maxMoisture = 70.0;
    private double usedWater;

    public IrrigationSystem(String id, int powerLevel, boolean isOn, double irrigationAmount) {
        super(id, powerLevel, isOn);
        this.irrigationAmount = irrigationAmount;
    }

    @Override
    public void applyEffect(Greenhouse greenhouse) {
        if (greenhouse == null) {
            return;
        }

        if (greenhouse.waterLevel <= 0.0) {
            turnOff();
            System.out.println("Su tankı boş");
            return;
        }

        // Nem minimum eşiğe inerse açılır, maksimum eşiğe çıkarsa kapanır
        if (greenhouse.soilMoisture <= minMoisture) {
            turnOn();
        } else if (greenhouse.soilMoisture >= maxMoisture) {
            turnOff();
        }

        if (isOn()) {
            double availableWater = Math.min(irrigationAmount, greenhouse.waterLevel);
            greenhouse.soilMoisture = Math.min(greenhouse.soilMoisture + availableWater, maxMoisture);
            greenhouse.waterLevel -= availableWater;
            usedWater += availableWater;

            if (greenhouse.waterLevel <= 0.0) {
                System.out.println("Su tankı boş");
                turnOff();
            } else if (greenhouse.soilMoisture >= maxMoisture) {
                turnOff();
            }
        }
    }

    public double getIrrigationAmount() {
        return irrigationAmount;
    }

    public void setIrrigationAmount(double irrigationAmount) {
        this.irrigationAmount = irrigationAmount;
    }

    public double getUsedWater() {
        return usedWater;
    }
}