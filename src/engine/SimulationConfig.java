package engine;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class SimulationConfig {
    private long seed;
    private  String scenario;
    private Map<String, String> parameters;

    public SimulationConfig() {
        this.seed = 12345L; //default seed
        this.scenario = "Baseline";
        this.parameters = new HashMap<>();
        loadDefaultParameters();
    }

    private void loadDefaultParameters() {
        parameters.put("arrivalRatePerHour", "180.0"); // PLACEHOLDER: "hundreds of vehicles per hour"
        parameters.put("peakWindowDuration", "3600.0"); // 8:00-9:00 am
        parameters.put("motorcycleShare", "0.6667"); // 2 motorcycles : 1 car
        parameters.put("studentShare", "0.60");
        parameters.put("facultyShare", "0.30");  // guests = the remaining 10%
        parameters.put("gate1Share", "0.75");  // entry split Gate 1 / Gate 2
        parameters.put("carInspectionTime", "30.0");
        parameters.put("motorcycleInspectionTime", "20.0");
        parameters.put("inspectionSpread", "0.25"); // inspection = mean * Uniform(1-0.25, 1+0.25)
        parameters.put("exitServiceTime", "5.0"); // time to pass an exit lane (no inspection)
        parameters.put("patienceMin", "480.0"); // 8 minutes
        parameters.put("patienceMax", "600.0"); // 10 minutes
        parameters.put("dwellMean", "9000.0"); // PLACEHOLDER: 2.5 h, normal distribution
        parameters.put("dwellSd", "3600.0"); // PLACEHOLDER: 1 h
        parameters.put("dwellMin", "900.0"); // Nobody stays past 15 minutes
    }

    // key-value file format
    //format from w3school

    public void load(String filePath) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] parts = line.split("=", 2);
                if(parts.length == 2) {
                    String key = parts[0].trim();
                    String value = parts[1].trim();

                    if(key.equalsIgnoreCase("seed")) {
                        this.seed = Long.parseLong(value);
                    } else if (key.equalsIgnoreCase("scenario")) {
                        this.scenario = value;
                    } else {
                        parameters.put(key, value);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Could not load config file, switching to default parameters" +  e.getMessage());
        }
    }

    public SimulationConfig copy() {
        SimulationConfig c = new SimulationConfig();
        c.seed = this.seed;
        c.scenario = this.scenario;
        c.parameters = new HashMap<>(this.parameters);
        return c;
    }

    //Getters and Setters

    public long getSeed() {
        return seed;
    }

    public void setSeed(long seed) {
        this.seed = seed;
    }

    public String getScenario() {
        return scenario;
    }

    public void setScneario(String scenario) {
        this.scenario = scenario;
    }

    public Map<String, String> getParameters() {
        return parameters;
    }

    public String getParameters(String key) {
        return parameters.get(key);
    }

    public void setParameter(String key, double value) {
        parameters.put(key, String.valueOf(value));
    }

    public double getDouble (String key) {
        String value = parameters.get(key);
        if (value == null) {
            throw new IllegalStateException("Missing simulation Parameter: " + key);
        }
        return Double.parseDouble(value);
    }
}

