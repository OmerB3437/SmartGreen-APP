package SMARTGREEN.repository;

import SMARTGREEN.model.sensor.Sensor;
import java.util.ArrayList;
import java.util.List;

public class SensorRepository {
    public final List<Sensor> all = new ArrayList<>(); // <-- tanım burada
    public void add(Sensor sensor) {
        all.add(sensor);
    }

    public List<Sensor> getAll() {
        return all;
    }
}
