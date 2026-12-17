package SMARTGREEN.repository;

import SMARTGREEN.model.plant.Plant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PlantRepository {


    private final List<Plant> plants = new ArrayList<>();// plantların durduğu liste

      public void add(Plant plant){
          if(plant == null) {
              throw new IllegalArgumentException("plant bos olamaz.");
          }
          plants.add(plant);
      }

      public void remove(Plant plant){
          plants.remove(plant);
      }
      public Plant findByName(String name){
          for(Plant plant : plants){
              if(plant.getName().equalsIgnoreCase(name)) {
                  return plant;
              }
          }
      }
         return null;

          public List<Plant>  getAll(){
              return new ArrayList<>(plants);
          }




      }






}
