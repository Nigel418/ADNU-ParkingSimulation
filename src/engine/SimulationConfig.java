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
        parameters.put("arrivalRate", "2.0");
        parameters.put("peakWindowDuration", "3600.0");
        parameters.put("carInspectionTime", "30.0");
        parameters.put("motorcycleInspectionTime", "20.0");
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
}

