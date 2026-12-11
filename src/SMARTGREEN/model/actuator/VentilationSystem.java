package GREENSMART.model.actuator;

import GREENSMART.model.greenhouse.Greenhouse;

public class VentilationSystem extends GREENSMART.model.actuator.Actuator {
    double ventilationRate;

    public VentilationSystem(String id,int powerLevel,boolean isOn,double ventilationRate){
        super(id,powerLevel,isOn);
        this.ventilationRate=ventilationRate;
    }

    @Override
    public void applyEffect(Greenhouse greenhouse) {
        if(greenhouse==null){
            return;
        }if(greenhouse.ventilationLevel<=10.0){
            turnOn();
        } else if (greenhouse.ventilationLevel>=50.0) {
            turnOff();
        }if(isOn()){
            greenhouse.ventilationLevel+=ventilationRate;
        }
    }
}

