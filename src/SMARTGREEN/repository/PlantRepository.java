package SMARTGREEN.repository;

import SMARTGREEN.model.plant.Plant;
import java.util.ArrayList;
import java.util.List;

public class PlantRepository {


    private final List<Plant> plants = new ArrayList<>();// plantların durduğu liste

      public boolean add(Plant plant){
          if(plant == null || plant.getName() == null || findByName(plant.getName()) !=null) {
             return false;
          }
          plants.add(plant);
          return true;
      }

      public boolean remove(Plant plant){

          if(plant == null) return false;

          return plants.remove(plant);
      }
      public Plant findByName(String name) {
          if (name == null) return null;

          for (Plant plant : plants) {

              if (plant.getName() != null &&
                      plant.getName().equalsIgnoreCase(name)) {
                  return plant;
              }
          }

          return null;
      }

    public List<Plant> getAll() {
        return new ArrayList<>(plants);
    }
}
