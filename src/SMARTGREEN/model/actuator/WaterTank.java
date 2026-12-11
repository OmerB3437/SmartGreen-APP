
package GREENSMART.model.actuator;

public class WaterTank {
    double capacity;//depo kapasitesi
    double currentLevel;//depodaki mevcut su

    public WaterTank(double capacity, double initialLevel){
        this.capacity=Math.max(0.0,capacity);
        this.currentLevel=Math.min(Math.max(0.0,initialLevel),this.capacity);
        //min 0.0 altına inmemesi için ve max ın kapasiteyi aşmaması için
    }
    public boolean isFull(){
        return currentLevel>=capacity;
        //güncel su kapasiteye eşit
    }
    public boolean isEmpty(){
        return  currentLevel<=0.0;
    }
    public boolean hasEnoughWater(double amount){
        return amount> 0&& currentLevel>=amount;
        //amount pozitif olmalı depoda amount kadar su olmalı değilse false
    }
    public double consumeWater(double amount){
        if(amount==0||isEmpty()){
            return 0.0;
            // depo boşsa su harcama 0.0 döndürür
        }
        double used=Math.min(currentLevel,amount);
        currentLevel-=used;
        return used;
        //istenen kadar su yoksa olan su kullanıllır  güncel-kullanılan geri dödürür
    }
    public void refill(){
        this.currentLevel=this.capacity;
        //depoyu tam kapasite doldurur
    }

    public void addWater(double amount){
        if(amount<=0){
            return;
            //miktar pozitifse mevcut seviyeye ekler kapasiteye eşitlenip sınırlanır
        }
        this.currentLevel=Math.min(this.capacity,this.currentLevel+amount);
    }
}
