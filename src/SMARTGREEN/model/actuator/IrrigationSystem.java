package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;

/**
 * Sera toprak nemini korumaktan sorumlu sulama aktüatörü sınıfı.
 * Su tankı seviyesini ve minimum/maksimum nem eşiklerini dikkate alarak sulama uygular.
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

    // Kimlik, başlangıç durumu ve sulama miktarı ile sulama sistemi oluşturur
    public IrrigationSystem(String id, boolean isOn, double irrigationAmount) {
        super(id, isOn);
        this.irrigationAmount = irrigationAmount;
    }

    // Sulama sistemini açar ve konsola bilgilendirme mesajı yazar
    @Override
    public void turnOn() {
        super.turnOn();
        System.out.println("[" + id + "] Sulama sistemi açıldı.");
    }

    // Sulama sistemini kapatır ve konsola bilgilendirme mesajı yazar
    @Override
    public void turnOff() {
        super.turnOff();
        System.out.println("[" + id + "] Sulama sistemi kapatıldı.");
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

        // Nem minimum eşiğe inerse açılır, maksimum eşiğe çıkarsa kapanır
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

    // Tek seferlik sulama miktarını günceller
    public void setIrrigationAmount(double irrigationAmount) {
        this.irrigationAmount = irrigationAmount;
    }

    // Toplam harcanan su miktarını döndürür
    public double getUsedWater() {
        return usedWater;
    }
}