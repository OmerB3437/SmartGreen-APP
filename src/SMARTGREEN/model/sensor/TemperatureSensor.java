package SMARTGREEN.model.sensor;

public class TemperatureSensor extends Sensor{
    private double ambientTemperature; // Dış ortam sıcaklığı (°C)
    private static final double HEAT_LOSS_RATE = 0.05;       // Dış ortama ısı geçiş/kayıp oranı

    // 1. Varsayılan Gerçekçi Başlangıç Constructor'ı (22°C iç, 16°C dış ortam)
    public TemperatureSensor(String id, String name, String location) {
        super(id, name, location, "°C", 22.0, -20.0, 60.0);
        this.ambientTemperature = 16.0;
    }

    // 2. Özel Senaryo Constructor'ı (Kış gecesi, sıcak yaz günü vb. testler için)
    public TemperatureSensor(String id, String name, String location,double firstValue, double ambientTemperature)
    {
        super(id, name, location, "°C", firstValue, -20.0, 60.0);
        this.ambientTemperature = ambientTemperature;
    }

    @Override
    protected double calculateNextValue() {
        // Newton'un Soğuma/Isı Transferi yaklaşımı:
        // İç sıcaklık ile dış sıcaklık arasındaki farkın 'heatLossRate' kadarı ortama aktarılır.
        double temperatureDiff = ambientTemperature - getCurrentValue();
        return getCurrentValue() + (temperatureDiff * HEAT_LOSS_RATE);
    }

    // Getter Metotları
    public double getAmbientTemperature() {
        return this.ambientTemperature;
    }

    public double getHeatLossRate() {
        return this.HEAT_LOSS_RATE;
    }

    //Setter Metotları
    public void setAmbientTemperature(double ambientTemperature) {
        this.ambientTemperature = ambientTemperature;
    }

}
