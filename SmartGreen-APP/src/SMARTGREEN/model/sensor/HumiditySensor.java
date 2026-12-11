package SMARTGREEN.model.sensor;

public class HumiditySensor extends Sensor{
    private double ambientHumidity;
    private static final double MOISTURE_EXCHANGE_RATE= 0.04;

    public HumiditySensor(String id,String name,String location){
        super(id,name,location,"%",60.0,0.0,100.0);
        this.ambientHumidity = 45.0;
    }

    public HumiditySensor(String id,String name,String location,double firstValue,double ambientHumidity){
        super(id,name,location,"%",firstValue,0.0,100.0);
        this.ambientHumidity = ambientHumidity;
    }

    @Override
    protected double calculateNextValue() {
        double humidityDiff = ambientHumidity - getCurrentValue();
        return  getCurrentValue() + (humidityDiff * MOISTURE_EXCHANGE_RATE);
    }

    //Getter
    public double getAmbientHumidity(){
        return this.ambientHumidity;
    }

    public double getMoistureExchangeRate(){
        return this.MOISTURE_EXCHANGE_RATE;
    }

    //Setter
    public void setAmbientHumidity(double ambientHumidity){
        if(ambientHumidity < 0.0 || ambientHumidity > 100.0) return;

        this.ambientHumidity = ambientHumidity;
    }

}
