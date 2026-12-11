package SMARTGREEN.model.actuator;

import GREENSMART.model.greenhouse.Greenhouse;

public class CoolingSystem extends GREENSMART.model.actuator.Actuator {
    double coolingRate ;

    public CoolingSystem(String id,int powerLevel,boolean isOn,double coolingRate){
        super(id,powerLevel,false);
        this.coolingRate=coolingRate;}
    public void applyEffect(Greenhouse greenhouse){
        if(greenhouse == null){
            return;
        }
        greenhouse.temperature=32.0;//Sensörden istenecek düzenleme lazım
        if(greenhouse.temperature>25.0){
            isOn=true;
        }else if(greenhouse.temperature<22.0){
            isOn=false;
        }
        if(isOn){
            greenhouse.temperature=greenhouse.temperature- coolingRate;
        }

    }
}




