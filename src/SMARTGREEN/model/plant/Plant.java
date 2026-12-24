package SMARTGREEN.model.plant;

public class Plant {
    private String name;
    private double minIdealTemperature, maxIdealTemperature;
    private double minIdealHumidity,maxIdealHumidity;
    private double minIdealSoilMoisture, maxIdealSoilMoisture;
    private double minIdealLight, maxIdealLight;                //Kapsülleme yaptık



    public Plant(String name, double minIdealTemperature, double maxIdealTemperature,double minIdealHumidity,double maxIdealHumidity, double minIdealSoilMoisture,
                 double maxIdealSoilMoisture
            , double minIdealLight,double  maxIdealLight) {            // constructor oluşturduk
        this.name = name;
        this.minIdealTemperature = minIdealTemperature;
        this.maxIdealTemperature = maxIdealTemperature;

        this.minIdealHumidity = minIdealHumidity;
        this. maxIdealHumidity = maxIdealHumidity;

        this.minIdealSoilMoisture = minIdealSoilMoisture;
        this.maxIdealSoilMoisture = maxIdealSoilMoisture;

        this.minIdealLight = minIdealLight;
        this.maxIdealLight = maxIdealLight;

        if(minIdealTemperature >= TEMP_MIN &&
           maxIdealTemperature <= TEMP_MAX &&
           minIdealTemperature <= maxIdealTemperature) {

            this.minIdealTemperature = minIdealTemperature;
            this.maxIdealTemperature = maxIdealTemperature;

        } else {
            System.out.println("Sicaklik degeri hatali");
        }

        if(minIdealHumidity >= HUMIDITY_MIN &&
           maxIdealHumidity<= HUMIDITY_MAX && minIdealHumidity  <= maxIdealHumidity ){

           this.minIdealHumidity = minIdealHumidity;
           this.maxIdealHumidity = maxIdealHumidity;
    }   else{
         System.out.println("Nem degeri hatali");
        }

        if(minIdealSoilMoisture >= SOIL_MOISTURE_MIN &&
        maxIdealSoilMoisture <= SOIL_MOISTURE_MAX &&
        minIdealSoilMoisture <= maxIdealSoilMoisture) {

            this.minIdealSoilMoisture = minIdealSoilMoisture;
            this.maxIdealSoilMoisture =maxIdealSoilMoisture;
        } else {
            System.out.println("Toprak nem degeri hatali");
        }

        if(minIdealLight >= LIGHT_MIN &&
        maxIdealLight <= LIGHT_MAX &&
        minIdealLight <= maxIdealLight ) {

            this.minIdealLight = minIdealLight;
            this.maxIdealLight = maxIdealLight;


        } else System.out.println("Isik degeri hatali");
    }

    public Plant() {
    }

    public boolean isTemparatureOptimal(double value) {
        return value >= minIdealTemperature && value <= maxIdealTemperature;
    }

    public boolean isHudimityOptimal(double value) {
        return value >= minIdealHumidity && value <= maxIdealHumidity;

    }
    public boolean isSoilMoisture(double value) {
        return value >= minIdealSoilMoisture && value <= maxIdealSoilMoisture;

    }
    public boolean isLightOptimal(double value) {
        return value >= minIdealLight && value <= maxIdealLight;          // tüm değişkenler için uygun değer aralığınını hesaplar

    }



    public String getName() {
        return name;
    }
    public double getMinIdealTemperature(){     // değişkenleri private olarak tanımladğımızdan(kapsülleme) dolayı get ile değerlerin okunmasını sağladık
        return minIdealTemperature;
    }
    public double getMaxIdealTemperature(){
        return maxIdealTemperature;
    }
    public double getMinIdealHumidity(){
        return minIdealHumidity;
    }
    public double getMaxIdealHumidity(){
        return maxIdealHumidity;
    }
    public double getMinIdealSoilMoisture(){
        return minIdealSoilMoisture;
    }
    public double getMaxIdealSoilMoisture(){
        return maxIdealSoilMoisture;
    }
    public double getMinIdealLight(){
        return minIdealLight;
    }
    public double getMaxIdealLight(){
        return maxIdealLight;
    }
    public static final double TEMP_MIN = -20.0;         //Değerleri sabit değişmemesi için final kullandık
    public static final double TEMP_MAX = 60.0;

    public static final double HUMIDITY_MIN = 0.0;
    public static final double HUMIDITY_MAX = 100.0;

    public static final double SOIL_MOISTURE_MIN = 0.0;
    public static final double SOIL_MOISTURE_MAX = 100.0;

    public static final double LIGHT_MIN = 0.0;
    public static final double LIGHT_MAX = 100000.0;


    public boolean isHumidityOptimal(int i) {
        return  false ;
    }

    public boolean isSoilMoistureOptimal(int i) {
        return false;
    }
}



