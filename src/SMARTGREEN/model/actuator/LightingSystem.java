package GREENSMART.model.actuator;

import GREENSMART.model.greenhouse.Greenhouse;

public class LightingSystem extends GREENSMART.model.actuator.Actuator {
    double lightRate;
    public LightingSystem(String id,int powerLevel,boolean isOn,double lightRate){
        super(id,powerLevel,isOn);
        this.lightRate=lightRate;
    }

    @Override
    public void applyEffect(Greenhouse greenhouse) {
        if(greenhouse==null){
            return;
        }
        if(greenhouse.lightLevel<=300){
            turnOn();
        } else if (greenhouse.lightLevel>=500) {
            turnOff();

        }if(isOn())
            greenhouse.lightLevel+=lightRate;
    }
}

