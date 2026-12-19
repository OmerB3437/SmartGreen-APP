package SMARTGREEN.repository;
import SMARTGREEN.model.sensor.Sensor;
import java.util.List;
import java.util.ArrayList;

public class SensorRepository {
    private final List<Sensor> sensors = new ArrayList<>();

    //Sensör ıd araması
    public Sensor findByID(String ID){
        if(ID == null) return null;

        for(Sensor current : sensors){
            if(current.getId() != null && current.getId().equalsIgnoreCase(ID)){
                return current;
            }
        }

        return null;
    }

    //sensor ekleme
    public boolean addSensor(Sensor sensor){
        if(sensor == null || findByID(sensor.getId()) != null) return false;

        sensors.add(sensor);
        return true;
    }

    //sensor silme
    public boolean removeSensor(String ID){
        Sensor target = findByID(ID);
        if(target != null) return sensors.remove(target);

        return false;
    }

    //getter metot tüm sensorler için aktif/kapalı (sensör durumlarını hocaya göstermemiz gerek)
    public  List<Sensor> getAllSensors(){
        return new ArrayList<>(sensors);
    }

    // Sadece aktif olan sensörleri döndüren getter metot
    public List<Sensor> getActiveSensors() {
        List<Sensor> activeSensors = new ArrayList<>();

        for (Sensor current : sensors) {
            if (current.isSensorActive()) {
                activeSensors.add(current);
            }
        }

        return activeSensors;
    }

    //Sensörlerin hangi bölgede olduklarını döndüren getter metot
    public List<Sensor> getSensorsByLocation(String location){
        List<Sensor> locations = new ArrayList<>();

        for(Sensor current : sensors){
            if(location != null && current.getLocation() != null && current.getLocation().equalsIgnoreCase(location)){
                locations.add(current); //Konum bilgilerini bu listeye ekler alt kısımda döndürüp verileri gösterir.
            }

        }
        return locations;
    }

    //aktif sensorlerin değerlerini okuma
    public void updateAllActiveSensor(){

        for(Sensor current : sensors){
            if(current.isSensorActive()){
                current.readValue();
            }
        }

    }

    public List<Sensor> getAllSensors() {
      return new ArrayList<>(sensors);
    }
}
