package GREENSMART.model.actuator;

import GREENSMART.model.greenhouse.Greenhouse;
import GREENSMART.model.actuator.WaterTank;

public class IrrigationSystem extends GREENSMART.model.actuator.Actuator {
    double IrrigationAmount;
    double minMoisture=30.0;
    double maxMoisture=70.0;
    double usedWater;

    public IrrigationSystem(String id,int powerLevel,boolean isOn,double IrigationAmount){
        super(id,powerLevel,isOn);
        this.IrrigationAmount=IrigationAmount;
    }

    @Override
    public void applyEffect(Greenhouse greenhouse) {
        if(greenhouse==null){
            return;
        }
        if(greenhouse.soilMoisture<=minMoisture){
            turnOn();
        }else if(greenhouse.soilMoisture>=maxMoisture){
            turnOff();
        }//burda minden küçükse çaluşır maxtan büyükse kapanır
        if (isOn()){
            greenhouse.soilMoisture+=IrrigationAmount;
            //isOn açıksa ikisi birbirine  eklenir
            if(greenhouse.soilMoisture>=maxMoisture){
                greenhouse.soilMoisture=Math.min(greenhouse.soilMoisture,maxMoisture);
                turnOff();
                //maxı aşmasın diye kısıtlanır kapatma komutu verilir
            }
            if(!isOn()){
                if(greenhouse.waterLevel==0.0){
                    System.out.println("Su tankı boş");
                }
            }
        }
    }
}

