package engine;

import java.io.FileWriter; // allows us to write files directly into disk
import java.io.IOException; // Provides easier file writing
import java.io.PrintWriter; // handles inputed/outputed exceptions using try except
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import model.Gate;
import model.Lane;
import model.ParkingZone;
import java.util.Map; //for occupancy in zones
import model.Direction;
import model.Vehicle;
import model.VehicleType;


public class StatisticsCollector {
    
    //per lane results
    private static class LaneStat {
        int count;
        double sumWait;
        double maxWait;
        double avgQueue;
        double utilization;
        int maxQueue;
        int endQueue;
        int endLoad;      // waiting + in the booth when the window closed
        boolean entry;
    }
    
    //per zone results
    private static class ZoneStat {
        int capacity;        // < 0 means "unlimited" (motorcycle zone)
        double lastTime;
        int lastOcc;
        double area;
        int peak;
        int finalOcc;
        double avgOcc;
    }
    
    
    private List<Double> queueSamples; // queue length of arriving
    private List<Double> waitTimes; // time in entry lane before inspection
    private List<Double> exitWaitTimes; // time in exit lane
    private List<Double> parkingWaitTimes; // time in waiting pool for cars that got a slot
    private Map<String, Integer> occupancy;
    private Map<String, LaneStat> laneStats;
    private Map<String, ZoneStat> zoneStats; 
    private Map<String, Integer> eventCounts;
    private int overflowOutside;
    private List<Double> campusTimes;
    private int totalArrivals;
    private int carArrivals;
    private int motorcycleArrivals;
    private int carsParkedImmediately;
    private int motorcyclesParked;
    private int parkedAfterWait;
    private int stillWaiting;
    private int departuresOfInitial;
    private double windowEnd = Double.POSITIVE_INFINITY;

    public StatisticsCollector() {
        this.queueSamples = new ArrayList<>();
        this.waitTimes = new ArrayList<>();
        this.exitWaitTimes = new ArrayList<>();
        this.parkingWaitTimes = new ArrayList<>();
        this.occupancy = new HashMap<>();
        this.laneStats = new LinkedHashMap<>();
        this.zoneStats = new LinkedHashMap<>();
        this.eventCounts = new LinkedHashMap<>();
        this.campusTimes = new ArrayList<>();
        this.overflowOutside = 0;
    };

    public void setWindowEnd(double windowEnd) {
        this.windowEnd = windowEnd;
    }

    public void record(Event event) {
        eventCounts.merge(event.getClass().getSimpleName(), 1, Integer::sum);

    }

    public void registerLane(Lane lane) {
        LaneStat s = laneStats.computeIfAbsent(lane.getLabel(), k -> new LaneStat());
        s.entry = lane.getDirection() == Direction.ENTRY;
    }

    public void recordArrival(Vehicle vehicle) {
        totalArrivals++;
        if (vehicle.getType() == VehicleType.CAR) {
            carArrivals++;
        } else {
            motorcycleArrivals++;
        }
    }

    public void recordQueueSample(double queueLength) {
        queueSamples.add(queueLength);
    }

    public void recordWaitTime(double waitTime) {
        waitTimes.add(waitTime);
    }

    // called every time a vehicle STARTS service in a lane (wait = 0 if the booth was idle)
    public void recordLaneWait(Lane lane, double wait) {
        LaneStat s = laneStats.computeIfAbsent(lane.getLabel(), k -> new LaneStat());
        s.count++;
        s.sumWait += wait;
        s.maxWait = Math.max(s.maxWait, wait);
        if (lane.getDirection() == Direction.ENTRY) {
            recordWaitTime(wait);
        } else {
            exitWaitTimes.add(wait);
        }
    }

    // time from 8-9 is the only one counted
    public void recordParkedImmediately(Vehicle vehicle, double time) {
        if (time > windowEnd) {
            return;
        }
        if (vehicle.getType() == VehicleType.CAR) {
            carsParkedImmediately++;
        } else {
            motorcyclesParked++;
        }
    }

    public void recordParkedAfterWait(double wait) {
        parkedAfterWait++;
        parkingWaitTimes.add(wait);
    }
    
    public void initOccupancy(String zoneName, int currentOccupancy, int capacity) {
        ZoneStat z = new ZoneStat();
        z.capacity = capacity;
        z.lastTime = 0.0;
        z.lastOcc = currentOccupancy;
        z.peak = currentOccupancy;
        zoneStats.put(zoneName, z);
        occupancy.put(zoneName, currentOccupancy);
    }
    
    public void updateOccupancy(String zoneName, int currentOccupancy, double time) {
        ZoneStat z = zoneStats.get(zoneName);
        double t = Math.min(time, windowEnd);
        if (t > z.lastTime) {
            z.area += z.lastOcc * (t - z.lastTime);
            z.lastTime = t;
        }
        z.lastOcc = currentOccupancy;
        if (time <= windowEnd && currentOccupancy > z.peak) {
            z.peak = currentOccupancy;
        }
        occupancy.put(zoneName, currentOccupancy);
    }

    public void recordDeparture(Vehicle vehicle, double departureTime) {
        if (departureTime > windowEnd) {
            return;
        }
        if (vehicle.getArrivalTime() < 0) {
            departuresOfInitial++;
            return;
        }
        campusTimes.add(departureTime - vehicle.getArrivalTime());
    }

    // Called once, at the moment the window ends
    public void takeWindowEndSnapshot(List<ParkingZone> zones, List<Gate> gates, int waitingNow) {
        stillWaiting = waitingNow;
        for (ParkingZone zone : zones) {
            ZoneStat z = zoneStats.get(zone.getName());
            z.area += z.lastOcc * (windowEnd - z.lastTime);
            z.lastTime = windowEnd;
            z.finalOcc = z.lastOcc;
            z.avgOcc = z.area / windowEnd;
        }
        for (Gate gate : gates) {
            for (Lane lane : gate.getLanes()) {
                LaneStat s = laneStats.computeIfAbsent(lane.getLabel(), k -> new LaneStat());
                s.avgQueue = lane.getAverageQueueLength();
                s.utilization = lane.getUtilization();
                s.maxQueue = lane.getMaxQueue();
                s.endQueue = lane.getQueueSize();
                s.endLoad = lane.getLoad();
                s.entry = lane.getDirection() == Direction.ENTRY;
            }
        }
    }
    
    //report

    private static double mean(List<Double> values) {
        if (values.isEmpty()) {
            return 0.0;
        }
        double sum = 0.0;
        for (double v : values) {
            sum += v;
        }
        return sum /values.size();
    }

    private static double max(List<Double> values) {
        double m = 0.0;
        for (double v : values) {
            m = Math.max(m, v);
        }
        return m;
    }

    //THIS IS CONSIDERED ONE RUN
    public Map<String, Double> summary() {
        Map<String, Double> m = new LinkedHashMap<>();
        m.put("Total Arrivals", (double) totalArrivals);
        m.put("Car Arrivals", (double) carArrivals);
        m.put("Motorcycle Arrivals", (double) motorcycleArrivals);
        m.put("Cars Parked Immediately", (double) carsParkedImmediately);
        m.put("Motorcycles Parked", (double) motorcyclesParked);
        m.put("Cars Parked After Waiting", (double) parkedAfterWait);
        m.put("Overflow Outside", (double) overflowOutside);
        m.put("Cars Still Waiting At Window End", (double) stillWaiting);
        int inGate = 0;
        for (LaneStat ls : laneStats.values()) {
            if (ls.entry) {
                inGate += ls.endLoad;
            }
        }
        m.put("Vehicles Still In Entry Gates At Window End", (double) inGate);
        m.put("Overflow Rate (% of car arrivals)", carArrivals == 0 ? 0.0 : 100.0 * overflowOutside / carArrivals);
        m.put("Avg Entry Wait (s)", mean(waitTimes));
        m.put("Max Entry Wait (s)", max(waitTimes));
        m.put("Avg Queue Length Seen By Arrivals", mean(queueSamples));
        m.put("Avg Parking Wait (s)", mean(parkingWaitTimes));
        m.put("Departures Of Window Arrivals", (double) campusTimes.size());
        m.put("Departures Of Initial Vehicles", (double) departuresOfInitial);
        m.put("Avg Time On Campus (s)", mean(campusTimes));

        for (Map.Entry<String, LaneStat> e : laneStats.entrySet()) {
            LaneStat s = e.getValue();
            String k = e.getKey();
            m.put(k + " Avg Wait (s)", s.count == 0 ? 0.0 : s.sumWait / s.count);
            m.put(k + " Max Wait (s)", s.maxWait);
            m.put(k + " Avg Queue Length", s.avgQueue);
            m.put(k + " Max Queue Length", (double) s.maxQueue);
            m.put(k + " Queue At Window End", (double) s.endQueue);
            m.put(k + " Utilization", s.utilization);
        }
        for (Map.Entry<String, ZoneStat> e : zoneStats.entrySet()) {
            ZoneStat z = e.getValue();
            String k = e.getKey();
            m.put("Zone " + k + " Occupancy At Window End", (double) z.finalOcc);
            m.put("Zone " + k + " Avg Occupancy", z.avgOcc);
            m.put("Zone " + k + " Peak Occupancy", (double) z.peak);
            if (z.capacity > 0) {
                m.put("Zone " + k + " Utilization (%)", 100.0 * z.avgOcc / z.capacity);
            }
        }
        return m;
    }

    public static String format(double v) {
        if (v == Math.rint(v) && Math.abs(v) < 1e12) {
            return String.valueOf((long) v);
        }
        return String.format("%.4f", v);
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

    public void addOverflow() {
        overflowOutside++;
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

    public Map<String, Integer> getEventCounts() {
        return eventCounts;
    }

    public int getOverflowOutside() {
        return overflowOutside;
    }

    
}
