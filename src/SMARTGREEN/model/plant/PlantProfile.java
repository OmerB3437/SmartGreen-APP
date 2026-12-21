package SMARTGREEN.model.plant;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PlantProfile {
   private final int profileID;
   private String profilName;
   private Plant plant;       // profilin hangi bitki türüne ait olduğunu tutar
   private LocalDate plantingDate;  // bitkinin ekildiği tarihi tutar
   private String location;     // bitkinin ekildiği konumu tutar


public PlantProfile(int profileID, String profilName, Plant plant,LocalDate plantingDate,String location){

    this.profileID=profileID;
    this.profilName=profilName;
    this.plant=plant;
    this.plantingDate=plantingDate;
    this.location=location;;

    this.records =new ArrayList();
}

public void getprofileName(){
    return profilName;
}
public void getplant(){
    return plant;
}
public void getPlantingDate(){
    return plantingDate;
}
public void getlocation(){
    return location;
}

public void setProfilName(){
    this.profilName=profilName;
}
public void setPlant(){
    this.plant=plant;
}
public void setPlantingDate(){
    this.plantingDate=plantingDate;
}
public void setLocation(){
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

public GrowthRecord getLatestRecord(){
     if(records.isEmpty()){
         return null;
     }
     return records.get(records.size()-1);    // listenin sonundaki büyüme kaydını döndürür

 public void clearRecords(){
     records.clear();
    }




 }

}
