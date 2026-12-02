package SMARTGREEN.model.sensor;

import java.time.LocalDateTime;

public abstract class Sensor {
    private String id;
    private String unit; //birim °C vs.
    private double minHardwareLimit; //sensör donanımındaki min gösterebileceği değer
    private double maxHardwareLimit; //sensör donanımındaki max gösterebileceği değer

    private String name;
    private String location;    //Sensörün seradaki bulunduğu bölge ismi
    private double currentValue;
    private double previousValue;
    private boolean sensorActive;
    private boolean manualMode;
    private LocalDateTime lastUpdate;

        public Sensor(String id,String name , String location ,String unit ,double firstValue, double minHardwareLimit,double maxHardwareLimit) // sensör için ekstra değer girmen gerekir
        {
            this.id = id;
            this.name = name;
            this.location = location;
            this.unit = unit;

            if (minHardwareLimit >= maxHardwareLimit) {
                System.out.println("Uyarı: Alt sınır üst sınırdan küçük olmalıdır. Varsayılan sınırlar atandı.");
                this.minHardwareLimit = 0.0;
                this.maxHardwareLimit = 100.0;
            } else {
                this.minHardwareLimit = minHardwareLimit;
                this.maxHardwareLimit = maxHardwareLimit;
            }

            this.currentValue = limitToRange(firstValue);
            this.previousValue = this.currentValue;
            this.sensorActive = true;
            this.manualMode = false;
            this.lastUpdate = LocalDateTime.now();

        }

    public Sensor(String id, String name, String location, String unit,double minHardwareLimit, double maxHardwareLimit)  //sensörün değerini , orta değere direkt atar
    {

        this(id, name, location, unit, (minHardwareLimit + maxHardwareLimit) / 2.0, minHardwareLimit, maxHardwareLimit);

    }

    protected double limitToRange(double value) //girilen sayıyı max ve min değerler arasına gerçeğe uygun şekilde atar
    {
        if(value > maxHardwareLimit){
            return maxHardwareLimit;
        }
        else if(value < minHardwareLimit){
            return minHardwareLimit;
        }
        return value;
    }

    protected  abstract double calculateNextValue();

    public final double readValue()
    {
        if (!sensorActive) {
            System.out.println(name + " is currently inactive!");
            return this.currentValue;
        }

        this.previousValue = this.currentValue;

        if (!manualMode) {
            this.currentValue = limitToRange(calculateNextValue());
        }

        this.lastUpdate = LocalDateTime.now();
        return this.currentValue;
    }

    public void setManualValue(double newValue){
        this.manualMode = true;
        this.previousValue = this.currentValue;
        this.currentValue = limitToRange(newValue);
        this.lastUpdate = LocalDateTime.now();
    }

    public void applyActuatorEffect(double delta) //fark değerini sisteme uygular
    {
        if(sensorActive && !manualMode){
            this.previousValue = this.currentValue;
            this.currentValue = limitToRange(this.currentValue + delta);
            this.lastUpdate = LocalDateTime.now();
        }
    }

    public void openToAutoMode() //otomatik modu aktifleştirir
    {
        this.manualMode=false;
    }

    //Getter metotlar
    public double getDelta(){
        return (this.currentValue - this.previousValue);
    }

    public String getId() {
        return this.id;
    }

    public String getUnit() {
        return this.unit;
    }

    public double getMinHardwareLimit() {
        return this.minHardwareLimit;
    }

    public double getMaxHardwareLimit() {
        return this.maxHardwareLimit;
    }

    public String getName() {
        return this.name;
    }

    public String getLocation() {
        return this.location;
    }

    public double getCurrentValue() {
        return this.currentValue;
    }

    public double getPreviousValue() {
        return this.previousValue;
    }

    public boolean isSensorActive() {
        return this.sensorActive;
    }

    public boolean isManualMode() {
        return this.manualMode;
    }

    public LocalDateTime getLastUpdate() {
        return this.lastUpdate;
    }

    //Setter metotlar

    public void setName(String name) {
        if(name != null){
            this.name = name;
        }
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setSensorActive(boolean sensorActive) {
        this.sensorActive = sensorActive;
    }

    //toString üzerine yazma : Değerleri pratik bir şekilde print etmek için
    @Override
    public String toString(){
        String modeText = manualMode ?  "MANUAL" : "AUTO";
        String activeText = sensorActive ? "ACTIVE" : "INACTIVE";

        return String.format("[%s] %s (%s): %.2f %s | Mode: %s | Status: %s",
                this.id, this.name, this.location, this.currentValue, this.unit, modeText, activeText);
    }
}
