package engine;

import java.io.FileWriter; // allows us to write files directly into disk
import java.io.IOException; // Provides easier file writing
import java.io.PrintWriter; // handles inputed/outputed exceptions using try except
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map; //for occupancy in zones
import model.Direction;
import model.Vehicle;


public class StatisticsCollector {
    private List<Double> queueSamples;
    private List<Double> waitTimes;
    private Map<String, Integer> occupancy;
    private int overflowOutside;
    private List<Double> campusTimes;

    public StatisticsCollector() {
        this.queueSamples = new ArrayList<>();
        this.waitTimes = new ArrayList<>();
        this.occupancy = new HashMap<>();
        this.campusTimes = new ArrayList<>();
        this.overflowOutside = 0;
    };

    public void record(Event event) {
        double eventTime = event.getTime();

        ServiceEndEvent sEvent = (ServiceEndEvent) event;
        if (sEvent.getLane().getDirection() == Direction.ENTRY) {
            double waitTime = eventTime - sEvent.getVehicle().getArrivalTime() - sEvent.getVehicle().inspectionTime();
            if (waitTime > 0) {
                recordWaitTime(waitTime);
            }
        } else if (event instanceof PatienceExpiryEvent) {
            addOverflow();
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

            //AVG campus time
            double avgCampusTime = campusTimes.isEmpty() ? 0.0 : campusTimes.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
            writer.println("Average Time on Campus (seconds), " + avgCampusTime);
            writer.println("Total Departures Recorded, " + campusTimes.size());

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

    public void recordDeparture(Vehicle vehicle, double departureTime) {
        double totalTimeOnCampus = departureTime - vehicle.getArrivalTime();
        campusTimes.add(totalTimeOnCampus);
    }
}
