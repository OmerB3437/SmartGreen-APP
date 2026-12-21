package SMARTGREEN.model.plant;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PlantProfile {
   private final int profileId;
   private String profileName;
   private Plant plant;       // profilin hangi bitki türüne ait olduğunu tutar
   private LocalDate plantingDate;  // bitkinin ekildiği tarihi tutar
   private String location;     // bitkinin ekildiği konumu tutar


public PlantProfile(int profileId, String profileName, Plant plant,LocalDate plantingDate,String location){

    this.profileId=profileId;
    this.profileName= profileName;
    this.plant=plant;
    this.plantingDate=plantingDate;
    this.location=location;

    this.records =new ArrayList();
}

public String getProfileName(){
    return this.profileName;
}
public Plant getPlant(){
    return this.plant;
}
public LocalDate getPlantingDate(){
    return this.plantingDate;
}
public String getLocation(){
    return this.location;
}
public int getProfileId(){
    return this.profileId;
}

public void setProfileName(String profileName){
    this.profileName=profileName;
}
public  void setPlant(Plant plant){
    this.plant=plant;
}
public void setPlantingDate(LocalDate plantingDate){
    this.plantingDate=plantingDate;
}
public void setLocation(String location){
    this.location=location;
}


 private List<GrowthRecord> records;



 public void addRecord(GrowthRecord record){

     if(record == null){
         throw new IllegalArgumentException("record bos olamaz.");
     }
     records.add(record);
 }

 public List<GrowthRecord> getRecords(){
     return new ArrayList<>(records);  //Değişiklik yapılmaması için listenin kopyasını dondurduk
 }

public int getRecordCount(){
     return records.size();     // bitkinin büyüme kaydını döndürür
}

public GrowthRecord getLatestRecord() {
    if (records.isEmpty()) {
        return null;
    }
    return records.get(records.size() - 1);    // listenin sonundaki büyüme kaydını döndürür
}

 public void clearRecords(){
     records.clear();
    }

 }

