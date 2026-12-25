package SMARTGREEN.model.actuator;

import SMARTGREEN.model.greenhouse.Greenhouse;
import SMARTGREEN.model.plant.Plant;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public abstract class Actuator {

    public record SafeRange(double minSafe, double maxSafe) {
        public SafeRange {
            if (!Double.isFinite(minSafe) || !Double.isFinite(maxSafe) || minSafe > maxSafe) {
                throw new IllegalArgumentException(
                        "Invalid safe range: minSafe=" + minSafe + ", maxSafe=" + maxSafe
                );
            }
        }
    }

    public enum PlantMetric {
        TEMPERATURE,
        HUMIDITY,
        SOIL_MOISTURE,
        LIGHT
    }

    protected final String id;
    public boolean isOn;
    private final String name;
    private final SafeRange defaultRange;
    private final PlantMetric metric;

    // İsteğe bağlı: belirli bir bitki için varsayılan/Plant değerini ezmek istersen
    private final Map<String, SafeRange> customPlantRanges = new HashMap<>();

    public Actuator(String id, boolean isOn, double minSafe, double maxSafe, String name) {
        this(id, isOn, minSafe, maxSafe, name, PlantMetric.TEMPERATURE);
    }

    public Actuator(
            String id,
            boolean isOn,
            double minSafe,
            double maxSafe,
            String name,
            PlantMetric metric
    ) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Actuator id cannot be null or blank.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Actuator name cannot be null or blank.");
        }
        this.id = id;
        this.isOn = isOn;
        this.name = name;
        this.defaultRange = new SafeRange(minSafe, maxSafe);
        this.metric = Objects.requireNonNull(metric, "metric cannot be null.");
    }

    public void turnOn() {
        this.isOn = true;
    }

    public void turnOff() {
        this.isOn = false;
    }

    public boolean isOn() {
        return isOn;
    }

    public String getName() {
        return name;
    }

    public String getId() {
        return id;
    }

    public PlantMetric getMetric() {
        return metric;
    }

    public void setCustomPlantRange(String plantName, double minSafe, double maxSafe) {
        if (plantName == null || plantName.isBlank()) {
            throw new IllegalArgumentException("Plant name cannot be null or blank.");
        }
        customPlantRanges.put(normalizeKey(plantName), new SafeRange(minSafe, maxSafe));
    }

    public SafeRange resolveRange(Plant plant) {
        if (plant != null) {
            SafeRange override = customPlantRanges.get(normalizeKey(plant.getName()));
            if (override != null) {
                return override;
            }
            return extractRangeFromPlant(plant, metric);
        }
        return defaultRange;
    }

    private SafeRange extractRangeFromPlant(Plant plant, PlantMetric targetMetric) {
        // Kendi Plant sınıfındaki getter adlarına göre burayı eşle
        return switch (targetMetric) {
            case TEMPERATURE -> new SafeRange(
                    plant.getMinIdealTemperature(),
                    plant.getMaxIdealTemperature()
            );
            case HUMIDITY -> new SafeRange(
                    plant.getMinIdealHumidity(),
                    plant.getMaxIdealHumidity()
            );
            case SOIL_MOISTURE -> new SafeRange(
                    plant.getMinIdealSoilMoisture(),
                    plant.getMaxIdealSoilMoisture()
            );
            case LIGHT -> new SafeRange(
                    plant.getMinIdealLight(),
                    plant.getMaxIdealLight()
            );
        };
    }

    private String normalizeKey(String plantName) {
        return plantName.trim().toLowerCase();
    }

    // Her aktüatör kendi sensör değerini Greenhouse'tan okur
    public abstract double readValue(Greenhouse greenhouse);

    // Varsayılan (bitkisiz) aralık kontrolü
    public void control(Greenhouse greenhouse) {
        control(greenhouse, null);
    }

    // Bitkiye özel ideal aralığa göre kontrol
    public void control(Greenhouse greenhouse, Plant plant) {
        if (greenhouse == null) {
            return;
        }
        double value = readValue(greenhouse);
        if (!Double.isFinite(value)) {
            System.out.println(name + " geçersiz sensör değeri");
            turnOff();
            return;
        }

        SafeRange range = resolveRange(plant);
        String label = (plant == null) ? name : name + " [" + plant.getName() + "]";

        if (value >= range.minSafe() && value <= range.maxSafe()) {
            System.out.println(label + " güvenli aralıkta (" + range.minSafe() + " - " + range.maxSafe() + ")");
            turnOff();
        } else if (value < range.minSafe()) {
            onLowValue(greenhouse, plant);
        } else {
            onHighValue(greenhouse, plant);
        }
    }

    public void onLowValue(Greenhouse greenhouse) {
        onLowValue(greenhouse, null);
    }

    public void onLowValue(Greenhouse greenhouse, Plant plant) {
        System.out.println(name + " düşük, açılıyor");
        turnOn();
        applyEffect(greenhouse);
    }

    public void onHighValue(Greenhouse greenhouse) {
        onHighValue(greenhouse, null);
    }

    public void onHighValue(Greenhouse greenhouse, Plant plant) {
        System.out.println(name + " yüksek uyarı");
        turnOff();
    }

    public abstract void applyEffect(Greenhouse greenhouse);
}