
package GREENSMART.model.actuator;

import GREENSMART.model.greenhouse.Greenhouse;

public class HeatingSystem extends GREENSMART.model.actuator.Actuator {
    double heatingRate;


    public HeatingSystem(String id,int powerLevel,boolean isOn,double heatingRate){
        super(id,powerLevel,false);
        this.heatingRate=heatingRate;
    }
    public void applyEffect(Greenhouse greenhouse) {
        if (greenhouse == null) {
            return;
        }
        if(greenhouse.temperature<=15.0) {
            turnOn();
        }else if(greenhouse.temperature>=30.0){
            turnOff();
        }
        if(isOn()){
            greenhouse.temperature+=heatingRate;
        }
    }
}



