package SMARTGREEN.service;

import SMARTGREEN.model.plant.Plant;
import SMARTGREEN.repository.PlantRepository;

import java.util.List;

// Bitki işlemlerini yöneten servis (ekleme, silme, bulma, listeleme)
public class PlantService {

    private final PlantRepository plantRepository; // bitki deposu

    public PlantService(PlantRepository plantRepository) {
        this.plantRepository = plantRepository;
    }

    // Yeni bitki ekler, null ise hata verir
    public void addPlant(Plant plant) {
        if (plant == null) {
            throw new IllegalArgumentException("Plant cannot be null.");
        }
        plantRepository.add(plant);
    }

    // Overloading: birden fazla bitkiyi tek seferde ekler
    public void addPlant(Plant... plants) {
        for (Plant plant : plants) {
            addPlant(plant);
        }
    }

    // Bitkiyi isme göre siler
    public void removePlant(String name) {
        Plant plant = findPlant(name);
        plantRepository.remove(plant);
    }

    // Bitkiyi isme göre bulur, yoksa hata verir
    public Plant findPlant(String name) {
        Plant plant = plantRepository.findByName(name);
        if (plant == null) {
            throw new IllegalArgumentException("Plant not found: " + name);
        }
        return plant;
    }

    // Tüm bitkileri döndürür
    public List<Plant> getAllPlants() {
        return plantRepository.getAll();
    }

    // Tüm bitkilerin adını yazdırır
    public void printAllPlants() {
        List<Plant> plants = getAllPlants();
        if (plants.isEmpty()) {
            System.out.println("No plants found.");
            return;
        }
        for (Plant plant : plants) {
            System.out.println("- " + plant.getName());
        }
    }

    // Toplam bitki sayısını yazdırır
    public void printSummary() {
        System.out.println("[Plant Service] Total plants: " + getAllPlants().size());
    }

    // Overriding: servis adını döndürür
    @Override
    public String toString() {
        return "Plant Service";
    }
}
