package engine;

import java.io.FileWriter; // allows us to write files directly into disk
import java.io.IOException; // Provides easier file writing
import java.io.PrintWriter; // handles inputed/outputed exceptions using try except
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map; //for occupancy in zones


public class StatisticsCollector {
    private List<Double> queueSamples;
    private List<Double> waitTimes;
    private Map<String, Integer> occupancy;
    private int overflowOutside;

    public StatisticsCollector() {
        this.queueSamples = new ArrayList<>();
        this.waitTimes = new ArrayList<>();
        this.occupancy = new HashMap<>();
        this.overflowOutside = 0;
    };

    public void record(Event event) {
        double eventTime = event.getTime();

        if (event instanceof ArrivalEvent) {
            //placeholder
        } else if (event instanceof ServiceEndEvent) {
            //placeholder
        } else if (event instanceof PatienceExpiryEvent) {
            //placeholder
        } else if (event instanceof DepartureEvent) {
            //placeholder
        }
    }

    //setters

    public void recordQueueSample(double queueLength) {
        queueSamples.add(queueLength);
    }

    public void recordWaitTime(double waitTime) {
        waitTimes.add(waitTime);
    }
    
    public void updateOccupancy(String zoneName, int currentOccupancy) {
        occupancy.put(zoneName, currentOccupancy);
    }

    public void addOverflow() {
        overflowOutside++;
    }

    public void exportCSV(String path) {
        try(PrintWriter writer = new PrintWriter(new FileWriter(path))) {
            writer.println("Metric, Value");
            writer.println("Total Overflow Outside, " + overflowOutside);
            writer.println("Total Wait Times Samples, " + waitTimes.size());
            writer.println("Total Queue Length Samples, " + queueSamples.size());

            for (Map.Entry<String, Integer> entry : occupancy.entrySet()) {
                writer.println("Zone Occupancy (" + entry.getKey() + "), " + entry.getValue());
            }
        } catch(IOException e) {
            e.printStackTrace();
        }
    }

    public List<Double> getQueueSamples() {
        return queueSamples;
    }

    public List<Double> getWaitTImes() {
        return waitTimes;
    }

    public Map<String, Integer> getOccupancy() {
        return occupancy;
    }

    public int getOverflowOutside() {
        return overflowOutside;
    }
}
