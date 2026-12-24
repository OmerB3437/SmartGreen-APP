package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;

/**
 * Sera toprak nemini korumaktan sorumlu sulama aktüatörü sınıfı.
 * Güvenli toprak nemi aralığını (30.0 - 70.0) denetler, su tankı seviyesini
 * kontrol eder ve açık durumdayken nemi artırıp tanktan su tüketir.
 */
public class IrrigationSystem extends Actuator {
    // Tek sulama uygulamasında verilmek istenen su/nem miktarı
    private double irrigationAmount;
    // Sulamanın tetiklenmesi için alt toprak nemi eşiği
    private double minMoisture;
    // Sulamanın durdurulması için üst toprak nemi eşiği
    private double maxMoisture;
    // Sistem çalıştığından beri harcanan toplam su miktarı
    private double usedWater;

    // Kimlik, başlangıç durumu ve sulama miktarı ile varsayılan nem eşiklerini kullanarak oluşturur
    public IrrigationSystem(String id, boolean isOn, double irrigationAmount) {
        // Güvenli nem eşiklerini (30.0 - 70.0) ve etiketi üst sınıfa iletir
        super(id, isOn, 30.0, 70.0, "Toprak Nemi / Sulama");
        this.minMoisture = 30.0;
        this.maxMoisture = 70.0;
        setIrrigationAmount(irrigationAmount);
    }

    // Sulama sistemini açar ve konsola bilgilendirme mesajı yazar
    @Override
    public void turnOn() {
        if (!isOn) {
            super.turnOn();
            System.out.println("[" + id + "] Sulama sistemi açıldı.");
        }
    }

    // Sulama sistemini kapatır ve konsola bilgilendirme mesajı yazar
    @Override
    public void turnOff() {
        if (isOn) {
            super.turnOff();
            System.out.println("[" + id + "] Sulama sistemi kapatıldı.");
        }
    }

    // Sera nesnesinden güncel toprak nemi değerini okur
    @Override
    protected double readValue(Greenhouse greenhouse) {
        return greenhouse.soilMoisture;
    }

    // Nem güvenli aralığın altına indiğinde tank boş değilse sulamayı açıp uygular
    @Override
    protected void onLowValue(Greenhouse greenhouse) {
        if (greenhouse.waterLevel <= 0.0) {
            turnOff();
            System.out.println("Su tankı boş");
            return;
        }
        turnOn();
        applyEffect(greenhouse);
    }

    // Nem güvenli aralığın üzerine çıktığında sulama sistemini kapatır
    @Override
    protected void onHighValue(Greenhouse greenhouse) {
        turnOff();
    }

    // Tank ve nem eşiklerini kontrol edip uygunsa toprak nemini artırır ve su tüketimini günceller
    @Override
    public void applyEffect(Greenhouse greenhouse) {
        if (greenhouse == null) {
            return;
        }

        // Tankta su yoksa sistemi kapatıp işlemi sonlandırır
        if (greenhouse.waterLevel <= 0.0) {
            turnOff();
            System.out.println("Su tankı boş");
            return;
        }

        // Nem alt eşiğe inerse açılır, üst eşiğe çıkarsa kapanır
        if (greenhouse.soilMoisture <= minMoisture) {
            turnOn();
        } else if (greenhouse.soilMoisture >= maxMoisture) {
            turnOff();
        }

        if (isOn()) {
            // Mevcut su miktarını aşmayacak şekilde sulama uygular ve maksimum nemi geçmez
            double availableWater = Math.min(irrigationAmount, greenhouse.waterLevel);
            greenhouse.soilMoisture = Math.min(greenhouse.soilMoisture + availableWater, maxMoisture);
            greenhouse.waterLevel -= availableWater;
            usedWater += availableWater;

            // Tank biterse veya hedef neme ulaşılırsa sistemi kapatır
            if (greenhouse.waterLevel <= 0.0) {
                System.out.println("Su tankı boş");
                turnOff();
            } else if (greenhouse.soilMoisture >= maxMoisture) {
                turnOff();
            }
        }
    }

    // Tek seferlik sulama miktarını döndürür
    public double getIrrigationAmount() {
        return irrigationAmount;
    }

    // Tek seferlik sulama miktarını negatif olmayacak şekilde günceller
    public void setIrrigationAmount(double irrigationAmount) {
        this.irrigationAmount = Math.max(0.0, irrigationAmount);
    }

    // Toplam harcanan su miktarını döndürür
    public double getUsedWater() {
        return usedWater;
    }
}