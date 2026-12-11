package SMARTGREEN.model.sensor;

public class LightSensor extends Sensor{
    private double ambientLight; //Güneş Işığı verisini tutacak
    private static final double LIGHT_TRANSMISSION_RATE = 0.25; //Sera camından ışık geçiş oranını tutucak

    public LightSensor(String id,String name,String location){
        super(id,name,location,"lux",10000.0,0.0,100000.0);
        this.ambientLight = 15000.0; //firstValue sera içindeki ışık miktarını tutuyor
    }
    public LightSensor(String id,String name,String location,double firstValue,double ambientLight){
        super(id,name,location,"lux",firstValue,0.0,100000.0);
        this.ambientLight = ambientLight;
    }

    @Override
    protected double calculateNextValue(){
        double lightDiff = ambientLight - getCurrentValue();
        return getCurrentValue() + (lightDiff * LIGHT_TRANSMISSION_RATE);
    }

    //Getter
    public double getAmbientLight() {
        return this.ambientLight;
    }

    public double getLightTransmissionRate() {
        return this.LIGHT_TRANSMISSION_RATE;
    }

    //Setter
    public void setAmbientLight(double ambientLight){
        if(ambientLight > 100000.0 || ambientLight < 0.0) return;

        this.ambientLight = ambientLight;

    }
}
