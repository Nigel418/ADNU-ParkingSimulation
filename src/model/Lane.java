package model;

import java.util.HashMap;
import java.util.ArrayDeque; //makes the creation of linked lists simple
import java.util.Map;
import java.util.Queue;

/*
    using FIFIO queue
    queue holds vehicles waiting
    busy is true when a vehicle is in a booth (being inspected or passing exit)
    Lane accumulates time weighted stats (average queue time and utilization)


*/

public class Lane {
    public static final double DEFAULT_EXIT_SERVICE_TIME = 5.0;
    private int id; //from Vehicle
    private int gateId;
    private Direction direction;
    private Queue<Vehicle> queue;
    private boolean busy;
    private Map<String, Double> serviceTimes; //server processing time

    //Time weighted statistics
    private double observationEnd = Double.POSITIVE_INFINITY;
    private double lastUpdate = 0.0;
    private double queueArea = 0.0;
    private double busyTime = 0.0;
    private int maxQueue = 0;
    private int served = 0;

    public Lane(int id, int gateId, Direction direction) {
        this.id = id;
        this.gateId = gateId;
        this.direction = direction;
        this.queue = new ArrayDeque<>();
        this.busy = false;
        this.serviceTimes = new HashMap<>();
    }

    //Brings under the curve
    private void advance(double now) {
        double t = Math.min(now, observationEnd);
        if (t > lastUpdate) {
            double dt = t - lastUpdate;
            queueArea += queue.size() * dt;
            if(busy) {
                busyTime += dt;
            }
            lastUpdate = t;
        }
    }

    //Vehicle waiting as the booth is occupied
    public void enqueue(Vehicle vehicle, double now) {
        advance(now);
        queue.offer(vehicle); //adds vehicle in queue
        if(queue.size() > maxQueue) {
            maxQueue = queue.size();
        }
    }

    public synchronized void startService(double now) {
        advance(now);
        busy = true;
    }

    public synchronized Vehicle endService(double now) {
        advance(now);
        served++;
        Vehicle next = queue.poll(); //retrieves and removes front head\
        busy = (next != null);
        return next; 
    }

    //How long booth needs for vehicle, Entry = inspection,  exit fixed time
    public double serviceTimeFor(Vehicle vehicle) {
        if (direction == Direction.ENTRY) {
            return vehicle.inspectionTime();
        } 
        return serviceTimes.getOrDefault(vehicle.getType().name(), DEFAULT_EXIT_SERVICE_TIME);
    }

    public boolean isBusy() {
        return busy;
    }

    public int getQueueSize() {
        return queue.size();
    }

    //vehicles in lane system + waiting in booth
    public int getLoad() {
        return queue.size() + (busy ? 1:0);
    }

    public Direction getDirection() {
        return direction;
    }

    public Map<String, Double> getServiceTimes() {
        return serviceTimes;
    }

    public int getID() {
        return id;
    }

    public int getGateId() {
        return gateId;
    }

    public String getLabel() {
        return "Gate" + gateId + " " + direction;
    }

    public void serviceTimes(String vehicleType, double time) {
        serviceTimes.put(vehicleType, time);
    }

    //STATISTICS

    public void setObservationEnd(double observationEnd) {
        this.observationEnd = observationEnd;
    }

    private double closeWindow() {
        double end = Double.isInfinite(observationEnd) ? lastUpdate : observationEnd;
        advance(end);
        return end;
    }

    //time averaged of vehicles waiting in observation window
    public double getAverageQueueLength() {
        double end = closeWindow();
        return end > 0 ? queueArea / end : 0.0;
    }

    public double getUtilization() {
        double end = closeWindow();;
        return end > 0 ? busyTime / end : 0.0;
    }
    
    public int getMaxQueue() {
        return maxQueue;
    }

    public int getServed() {
        return served;
    }

}