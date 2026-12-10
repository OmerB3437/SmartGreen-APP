package SMARTGREEN.model.plant;

import java.time.LocalDate;



public class GrowthRecord {
    private final LocalDate date;
    private final double heihgtCm;
    private final double temparature;
    private final double airHumidity;
    private final double soilMoistre;
    private final double light;


    public GrowthRecord(LocalDate date, double heihgtCm, double temparature, double airHumidity, double soilMoistre, double light) {

        if (date == null) {
            throw new IllegalArgumentException("Zaman damgası bos olamaz");
        }
        if (heightCm < 0) {
            throw new IllegalArgumentException("Boy negatif olamaz");
        }
        if (temparature < Plant.TEMP_MIN || temparature > Plant.TEMP_MAX) {
            throw new IllegalArgumentException("Gecersiz sıcaklık degeri");
        }
        if (airHumidity < Plant.HUMIDITY_MIN || airHumidity > Plant.HUMIDITY_MAX) {
            throw new IllegalArgumentException("Gecersiz hava nemi degeri");
        }
        if (soilMoistre < Plant.SOIL_MOISTURE_MIN || soilMoistre > Plant.SOIL_MOISTURE_MAX) {
            throw new IllegalArgumentException("gecersiz toprak nemi degeri");
        }
        if (light < Plant.LIGHT_MIN || light > Plant.LIGHT_MAX) {
            throw new IllegalArgumentException("Gecersiz ısık degeri");
        }
        this.date= date;
        this.heightcm= heightCm;
        this.temparature=temparature;
        this.airHumidity=airHumidity;
        this.soilMoistre=soilMoistre;
        this.light=light;

    }
    public LocalDate getDate(){
        return date;
    }
    public double getHeihght(){
        return HeightCm;
    }
    public double getTemparature(){
        return temparature;
    }
    public double getairHumidity(){
        return airHumidity;
    }
    public double getSoilMoistreoistre(){
        return soilMoistre;
    }
    public double getLight(){
        return light;
    }
   @Override
    public String toString(){
        return date +"| boy: " + heightCm +"cm,sıcaklık:" +temparature + "°C, hava nemi: % " +airHumidity+", toprak nemi:% " +soilMoistre +", ışık" +light+"lux";
   }
}









