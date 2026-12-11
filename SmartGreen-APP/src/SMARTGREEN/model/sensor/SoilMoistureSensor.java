package SMARTGREEN.model.sensor;

public class SoilMoistureSensor extends Sensor{

    private static final double EVAPORATION_RATE = 1.5; //Simülasyonun her adımında %1.5 buharlaştığını temsil eder

    //Varsayılan Yapıcı Metot
    public SoilMoistureSensor(String id,String name,String location){
        super(id,name,location,"%",50.0,0.0,100.0);
    }

    //Özel Seneryo Yapıcı Metot
    public SoilMoistureSensor(String id,String name,String location,double firstValue){
        super(id,name,location,"%",firstValue,0.0,100.0);
    }

    @Override
    protected double calculateNextValue(){
        return getCurrentValue() - EVAPORATION_RATE;
    }

    public double getEvaporationRate(){
        return this.EVAPORATION_RATE;
    }

}
