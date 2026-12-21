package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;

/**
 * Sera içindeki aktüatörler (ısıtma, soğutma, sulama, aydınlatma, havalandırma)
 * için ortak kimlik, açma/kapama durumu ve etki uygulama sözleşmesini sunan soyut temel sınıf.
 */
public abstract class Actuator {
    // Aktüatörün değişmez benzersiz kimliği
    protected final String id;
    // Aktüatörün güncel çalışma durumu (true: açık, false: kapalı)
    protected boolean isOn;

    // Geçerli bir kimlik ve başlangıç durumu ile aktüatör nesnesi oluşturur
    public Actuator(String id, boolean isOn) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Actuator id cannot be null or blank.");
        }
        this.id = id;
        this.isOn = isOn;
    }

    // Aktüatörü açık konuma getirir
    public void turnOn() {
        this.isOn = true;
    }

    // Aktüatörü kapalı konuma getirir
    public void turnOff() {
        this.isOn = false;
    }

    // Aktüatörün açık olup olmadığını döndürür
    public boolean isOn() {
        return isOn;
    }

    // Aktüatör kimliğini döndürür
    public String getId() {
        return id;
    }

    // Varsayılan görünen ad olarak aktüatör kimliğini döndürür
    public String getName() {
        return id;
    }

    // Aktüatörün sera ortamına uygulayacağı etkiyi alt sınıflarda tanımlar
    public abstract void applyEffect(Greenhouse greenhouse);
}